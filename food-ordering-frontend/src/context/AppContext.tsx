import {
  createContext,
  useContext,
  useState,
  useEffect,
  useCallback,
  type ReactNode,
  type FC,
} from 'react';
import type {
  User,
  UserRole,
  Restaurant,
  FoodItem,
  MenuCategory,
  Cart,
  Order,
  OrderStatus,
  Address,
  PaymentMethod,
  RestaurantStatus,
} from '../types';
import { cartApi } from '../api/cartApi';
import { restaurantApi } from '../api/restaurantApi';
import { addressApi } from '../api/addressApi';
import { orderApi } from '../api/orderApi';
import { useAuth } from './AuthContext';
import {
  mapCartResponseToCart,
  mapRestaurantResponseToRestaurant,
  mapAddressResponseToAddress,
  mapOrderResponseToOrder,
} from '../utils/mappers';
import type { CartResponse } from '../types/api';

interface AppContextType {
  // Authentication & User
  user: User | null;
  isAuthenticated: boolean;
  login: (role: UserRole, email?: string, name?: string) => void;
  logout: () => void;
  switchRole: (role: UserRole) => void;
  updateCurrentUser: (userData: Partial<User>) => void;

  // City Selection
  selectedCity: string;
  setSelectedCity: (city: string) => void;
  cities: string[];

  // Cart
  cart: Cart;
  fetchCart: () => Promise<void>;
  addToCart: (item: FoodItem, restaurant: Restaurant) => Promise<void>;
  removeFromCart: (itemGuid: string) => Promise<void>;
  updateQuantity: (itemGuid: string, quantity: number) => Promise<void>;
  clearCart: () => Promise<void>;

  // Orders
  orders: Order[];
  placeOrder: (
    deliveryAddress: Address,
    paymentMethod: PaymentMethod,
    orderNotes?: string
  ) => Order;
  updateOrderStatus: (orderGuid: string, newStatus: OrderStatus) => void;
  cancelOrder: (orderGuid: string) => void;
  getOrderById: (orderGuid: string) => Order | undefined;

  // Restaurants & Menu (Owner & Admin actions)
  restaurants: Restaurant[];
  categories: MenuCategory[];
  foodItems: FoodItem[];
  getRestaurantById: (restaurantGuid: string) => Restaurant | undefined;
  getMenuForRestaurant: (restaurantGuid: string) => {
    categories: MenuCategory[];
    items: FoodItem[];
  };
  addFoodItem: (item: Omit<FoodItem, 'itemGuid'>) => void;
  updateFoodItem: (item: FoodItem) => void;
  deleteFoodItem: (itemGuid: string) => void;
  toggleItemAvailability: (itemGuid: string) => void;
  addCategory: (category: Omit<MenuCategory, 'categoryGuid'>) => void;
  updateRestaurant: (restaurant: Restaurant) => void;
  updateRestaurantStatus: (restaurantGuid: string, status: RestaurantStatus) => void;

  // Addresses
  addresses: Address[];
  activeAddress: Address | null;
  addAddress: (address: Omit<Address, 'addressGuid'>) => void;
  updateAddress: (updatedAddress: Address) => void;
  removeAddress: (addressGuid: string) => void;
  refreshAddresses: () => Promise<void>;
  setActiveAddress: (address: Address) => void;
}

const initialCart: Cart = {
  restaurant: null,
  items: [],
  itemTotal: 0,
  taxAmount: 0,
  grandTotal: 0,
};

const extractCartResponse = (res: any): CartResponse => {
  if (res && typeof res === 'object') {
    if ('data' in res && res.data && typeof res.data === 'object' && 'items' in res.data) {
      return res.data as CartResponse;
    }
    if ('items' in res) {
      return res as CartResponse;
    }
  }
  return {
    cartGuid: '',
    restaurantGuid: '',
    restaurantName: '',
    items: [],
    totalAmount: 0,
  };
};

export const AppContext = createContext<AppContextType>({} as AppContextType);

export const AppProvider: FC<{ children: ReactNode }> = ({ children }) => {
  const {
    user: authUser,
    logout: authLogout,
    isAuthenticated: authIsAuthenticated,
    updateCurrentUser: authUpdateCurrentUser,
  } = useAuth();

  // Selected city preference from localStorage
  const [selectedCity, setSelectedCity] = useState<string>(() => {
    return localStorage.getItem('app_selected_city') || 'Bangalore';
  });

  // Entities initialized with empty states (no mock data)
  const [restaurants, setRestaurants] = useState<Restaurant[]>([]);
  const [categories, setCategories] = useState<MenuCategory[]>([]);
  const [foodItems, setFoodItems] = useState<FoodItem[]>([]);
  const [addresses, setAddresses] = useState<Address[]>([]);
  const [activeAddress, setActiveAddressState] = useState<Address | null>(null);
  const [cart, setCart] = useState<Cart>(initialCart);
  const [orders, setOrders] = useState<Order[]>([]);

  // Persist valid city selection preference
  useEffect(() => {
    localStorage.setItem('app_selected_city', selectedCity);
  }, [selectedCity]);

  // Derived unique cities from loaded real restaurants, including selectedCity
  const cities = Array.from(
    new Set([selectedCity, ...restaurants.map((r) => r.city).filter(Boolean)])
  );

  // Load real restaurants on mount
  useEffect(() => {
    let isMounted = true;
    const loadRestaurants = async () => {
      try {
        const res = await restaurantApi.getAllRestaurants();
        if (isMounted && res.success && res.data) {
          const mapped = res.data.map(mapRestaurantResponseToRestaurant);
          setRestaurants(mapped);
        }
      } catch (err) {
        console.error('Failed to load restaurants in AppContext:', err);
      }
    };

    loadRestaurants();
    return () => {
      isMounted = false;
    };
  }, []);

  // Fetch backend cart when authenticated
  const fetchCart = useCallback(async () => {
    const token = localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
    if (!token) {
      setCart(initialCart);
      return;
    }

    try {
      const res = await cartApi.getCart();
      if (res && res.success !== false) {
        const cartData = extractCartResponse(res);
        setCart(mapCartResponseToCart(cartData));
      }
    } catch (error: any) {
      console.error('Failed to fetch cart from backend:', error?.response?.data || error?.message || error);
      if (error?.response?.status === 401 || error?.response?.status === 403) {
        setCart(initialCart);
      }
    }
  }, []);

  useEffect(() => {
    if (authIsAuthenticated && authUser) {
      fetchCart();
    } else {
      setCart(initialCart);
    }
  }, [authIsAuthenticated, authUser, fetchCart]);

  // Refresh customer addresses from backend (active addresses only)
  const refreshAddresses = useCallback(async () => {
    try {
      const res = await addressApi.getAllAddresses();
      if (res.success && res.data) {
        // Backend returns addresses. Filter active addresses (isActive !== false)
        const activeOnly = res.data.filter((a) => a.isActive !== false);
        const mapped = activeOnly.map(mapAddressResponseToAddress);
        setAddresses(mapped);

        setActiveAddressState((prevActive) => {
          if (!prevActive) {
            return mapped.length > 0 ? (mapped.find((a) => a.isDefault) || mapped[0]) : null;
          }
          // If previous active address was soft-deleted, reset to first available active or null
          const stillExists = mapped.find((a) => a.addressGuid === prevActive.addressGuid);
          if (stillExists) {
            return stillExists;
          }
          return mapped.length > 0 ? (mapped.find((a) => a.isDefault) || mapped[0]) : null;
        });
      }
    } catch (err) {
      console.error('Failed to load customer addresses in AppContext:', err);
    }
  }, []);

  // Load real customer addresses when authenticated
  useEffect(() => {
    if (!authIsAuthenticated || !authUser) {
      setAddresses([]);
      setActiveAddressState(null);
      return;
    }

    refreshAddresses();
  }, [authIsAuthenticated, authUser, refreshAddresses]);

  // Load real customer orders when authenticated
  useEffect(() => {
    let isMounted = true;
    if (!authIsAuthenticated || !authUser) {
      setOrders([]);
      return;
    }

    const loadOrders = async () => {
      try {
        const res = await orderApi.getCustomerOrders();
        if (isMounted && res.success && res.data) {
          const mapped = res.data.map(mapOrderResponseToOrder);
          setOrders(mapped);
        }
      } catch (err) {
        console.error('Failed to load customer orders in AppContext:', err);
      }
    };

    loadOrders();
    return () => {
      isMounted = false;
    };
  }, [authIsAuthenticated, authUser]);

  // Auth functions - synchronized with AuthContext without mock data
  const login = (role: UserRole, email?: string, name?: string) => {
    if (authUser) {
      authUpdateCurrentUser({
        role,
        email: email || authUser.email,
        name: name || authUser.name,
      });
    }
  };

  const logout = () => {
    authLogout();
    setCart(initialCart);
    setOrders([]);
    setAddresses([]);
    setActiveAddressState(null);
  };

  const switchRole = (_role: UserRole) => {
    // Mock role switching removed
  };

  const updateCurrentUser = (userData: Partial<User>) => {
    authUpdateCurrentUser(userData);
  };

  // Cart operations using real backend cart API
  const addToCart = async (item: FoodItem, _restaurant: Restaurant) => {
    const token = localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
    if (!token) {
      console.warn('Cannot add to cart: User is not authenticated');
      alert('Please log in to add items to your cart.');
      return;
    }

    try {
      const res = await cartApi.addToCart({
        foodItemGuid: item.itemGuid,
        quantity: 1,
      });

      if (res && res.success !== false) {
        const cartData = extractCartResponse(res);
        setCart(mapCartResponseToCart(cartData));
      } else {
        const msg = res?.message || 'Failed to add item to cart';
        console.error('Add to cart API returned error response:', res);
        alert(msg);
      }
    } catch (error: any) {
      console.error('Add to cart API failed:', error?.response?.data || error?.message || error);
      const backendMsg = error?.response?.data?.message || 'Failed to add item to cart. Please try again.';
      alert(backendMsg);
    }
  };

  const removeFromCart = async (itemGuid: string) => {
    const token = localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
    if (!token) {
      alert('Please log in to modify cart.');
      return;
    }

    const cartItem = cart.items.find(
      (ci) => ci.foodItem.itemGuid === itemGuid || ci.cartItemGuid === itemGuid
    );

    if (!cartItem || !cartItem.cartItemGuid) {
      console.error('Cannot remove item: Cart item or cartItemGuid not found for itemGuid:', itemGuid);
      await fetchCart();
      return;
    }

    try {
      const res = await cartApi.removeCartItem(cartItem.cartItemGuid);
      if (res && res.success !== false) {
        await fetchCart();
      } else {
        const msg = res?.message || 'Failed to remove item from cart';
        console.error('Remove cart item API returned error response:', res);
        alert(msg);
      }
    } catch (error: any) {
      console.error('Remove cart item API failed:', error?.response?.data || error?.message || error);
      const backendMsg = error?.response?.data?.message || 'Failed to remove item from cart. Please try again.';
      alert(backendMsg);
    }
  };

  const updateQuantity = async (itemGuid: string, quantity: number) => {
    const token = localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
    if (!token) {
      alert('Please log in to modify cart.');
      return;
    }

    if (quantity <= 0) {
      await removeFromCart(itemGuid);
      return;
    }

    const cartItem = cart.items.find(
      (ci) => ci.foodItem.itemGuid === itemGuid || ci.cartItemGuid === itemGuid
    );

    if (!cartItem || !cartItem.cartItemGuid) {
      console.error('Cannot update quantity: Cart item or cartItemGuid not found for itemGuid:', itemGuid);
      await fetchCart();
      return;
    }

    try {
      const res = await cartApi.updateCartItem(cartItem.cartItemGuid, { quantity });
      if (res && res.success !== false) {
        const cartData = extractCartResponse(res);
        setCart(mapCartResponseToCart(cartData));
      } else {
        const msg = res?.message || 'Failed to update item quantity';
        console.error('Update cart item API returned error response:', res);
        alert(msg);
      }
    } catch (error: any) {
      console.error('Update cart item API failed:', error?.response?.data || error?.message || error);
      const backendMsg = error?.response?.data?.message || 'Failed to update quantity. Please try again.';
      alert(backendMsg);
    }
  };

  const clearCart = async () => {
    const token = localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
    if (!token) {
      setCart(initialCart);
      return;
    }

    try {
      const res = await cartApi.clearCart();
      if (res && res.success !== false) {
        setCart(initialCart);
      } else {
        const msg = res?.message || 'Failed to clear cart';
        console.error('Clear cart API returned error response:', res);
        alert(msg);
      }
    } catch (error: any) {
      console.error('Clear cart API failed:', error?.response?.data || error?.message || error);
      const backendMsg = error?.response?.data?.message || 'Failed to clear cart. Please try again.';
      alert(backendMsg);
    }
  };

  // Order operations
  const placeOrder = (
    deliveryAddress: Address,
    paymentMethod: PaymentMethod,
    orderNotes?: string
  ): Order => {
    const newOrder: Order = {
      orderGuid: `ORD-${Math.floor(10000 + Math.random() * 90000)}`,
      userGuid: authUser?.userGuid || '',
      userName: authUser?.name || 'Valued Customer',
      userPhone: authUser?.phone || '',
      restaurantGuid: cart.restaurant?.restaurantGuid || '',
      restaurantName: cart.restaurant?.name || 'Restaurant',
      restaurantAddress: cart.restaurant?.address || selectedCity,
      restaurantImage: cart.restaurant?.imageUrl || '',
      items: cart.items.map((ci) => ({
        itemGuid: ci.foodItem.itemGuid,
        name: ci.foodItem.name,
        price: ci.foodItem.price,
        quantity: ci.quantity,
        isVeg: ci.foodItem.isVeg,
        imageUrl: ci.foodItem.imageUrl,
      })),
      itemTotal: cart.itemTotal,
      deliveryFee: 0,
      platformFee: 0,
      taxAmount: cart.taxAmount,
      discountAmount: 0,
      grandTotal: cart.grandTotal,
      status: 'PLACED',
      paymentMethod,
      paymentStatus: paymentMethod === 'COD' ? 'PENDING' : 'SUCCESS',
      deliveryAddress,
      orderNotes,
      createdAt: new Date().toISOString(),
      estimatedDeliveryTime: new Date(Date.now() + 35 * 60 * 1000).toLocaleTimeString([], {
        hour: '2-digit',
        minute: '2-digit',
      }),
    };

    setOrders((prev) => [newOrder, ...prev]);
    clearCart();
    return newOrder;
  };

  const updateOrderStatus = (orderGuid: string, newStatus: OrderStatus) => {
    setOrders((prev) =>
      prev.map((ord) => (ord.orderGuid === orderGuid ? { ...ord, status: newStatus } : ord))
    );
  };

  const cancelOrder = (orderGuid: string) => {
    updateOrderStatus(orderGuid, 'CANCELLED');
  };

  const getOrderById = (orderGuid: string) => {
    return orders.find((o) => o.orderGuid === orderGuid);
  };

  // Restaurant & Menu operations
  const getRestaurantById = (restaurantGuid: string) => {
    return restaurants.find((r) => r.restaurantGuid === restaurantGuid);
  };

  const getMenuForRestaurant = (restaurantGuid: string) => {
    const restCategories = categories.filter((c) => c.restaurantGuid === restaurantGuid);
    const restItems = foodItems.filter((i) => i.restaurantGuid === restaurantGuid);
    return { categories: restCategories, items: restItems };
  };

  const addFoodItem = (itemData: Omit<FoodItem, 'itemGuid'>) => {
    const newItem: FoodItem = {
      ...itemData,
      itemGuid: `item-${Date.now()}`,
    };
    setFoodItems((prev) => [newItem, ...prev]);
  };

  const updateFoodItem = (item: FoodItem) => {
    setFoodItems((prev) => prev.map((fi) => (fi.itemGuid === item.itemGuid ? item : fi)));
  };

  const deleteFoodItem = (itemGuid: string) => {
    setFoodItems((prev) => prev.filter((fi) => fi.itemGuid !== itemGuid));
  };

  const toggleItemAvailability = (itemGuid: string) => {
    setFoodItems((prev) =>
      prev.map((fi) => (fi.itemGuid === itemGuid ? { ...fi, isAvailable: !fi.isAvailable } : fi))
    );
  };

  const addCategory = (categoryData: Omit<MenuCategory, 'categoryGuid'>) => {
    const newCategory: MenuCategory = {
      ...categoryData,
      categoryGuid: `cat-${Date.now()}`,
    };
    setCategories((prev) => [...prev, newCategory]);
  };

  const updateRestaurant = (updatedRestaurant: Restaurant) => {
    setRestaurants((prev) =>
      prev.map((r) =>
        r.restaurantGuid === updatedRestaurant.restaurantGuid ? updatedRestaurant : r
      )
    );
  };

  const updateRestaurantStatus = (restaurantGuid: string, status: RestaurantStatus) => {
    setRestaurants((prev) =>
      prev.map((r) => (r.restaurantGuid === restaurantGuid ? { ...r, status } : r))
    );
  };

  // Address operations
  const addAddress = async (addressData: Omit<Address, 'addressGuid'>) => {
    try {
      const res = await addressApi.createAddress({
        addressLine1: addressData.street,
        addressLine2: '',
        landmark: addressData.landmark,
        city: addressData.city,
        state: addressData.state || '',
        pinCode: addressData.pincode,
      });
      if (res.success && res.data) {
        const newAddr = mapAddressResponseToAddress(res.data);
        setAddresses((prev) => [...prev, newAddr]);
        if (addressData.isDefault || !activeAddress) {
          setActiveAddressState(newAddr);
        }
      }
    } catch (err) {
      console.error('Failed to create address via API:', err);
    }
  };

  const updateAddress = (updatedAddress: Address) => {
    setAddresses((prev) =>
      prev.map((addr) =>
        addr.addressGuid === updatedAddress.addressGuid ? updatedAddress : addr
      )
    );
    setActiveAddressState((prev) =>
      prev?.addressGuid === updatedAddress.addressGuid ? updatedAddress : prev
    );
  };

  const removeAddress = (addressGuid: string) => {
    setAddresses((prev) => prev.filter((addr) => addr.addressGuid !== addressGuid));
    setActiveAddressState((prev) => {
      if (prev?.addressGuid === addressGuid) {
        const remaining = addresses.filter((addr) => addr.addressGuid !== addressGuid);
        return remaining.length > 0 ? remaining[0] : null;
      }
      return prev;
    });
  };

  const setActiveAddress = (address: Address) => {
    setActiveAddressState(address);
  };

  return (
    <AppContext.Provider
      value={{
        user: authUser,
        isAuthenticated: authIsAuthenticated,
        login,
        logout,
        switchRole,
        updateCurrentUser,
        selectedCity,
        setSelectedCity,
        cities,
        cart,
        fetchCart,
        addToCart,
        removeFromCart,
        updateQuantity,
        clearCart,
        orders,
        placeOrder,
        updateOrderStatus,
        cancelOrder,
        getOrderById,
        restaurants,
        categories,
        foodItems,
        getRestaurantById,
        getMenuForRestaurant,
        addFoodItem,
        updateFoodItem,
        deleteFoodItem,
        toggleItemAvailability,
        addCategory,
        updateRestaurant,
        updateRestaurantStatus,
        addresses,
        activeAddress,
        addAddress,
        updateAddress,
        removeAddress,
        refreshAddresses,
        setActiveAddress,
      }}
    >
      {children}
    </AppContext.Provider>
  );
};

export const useApp = () => {
  const context = useContext(AppContext);
  if (!context) {
    throw new Error('useApp must be used within an AppProvider');
  }
  return context;
};
