import type {
  RestaurantResponse,
  FoodItemResponse,
  MenuCategoryResponse,
  CartResponse,
  CartItemResponse,
  AddressResponse,
  OrderResponse,
  OrderItemResponse,
  UserResponse,
} from '../types/api';
import type {
  Restaurant,
  FoodItem,
  MenuCategory,
  Cart,
  CartItem,
  Address,
  Order,
  OrderItem,
  User,
} from '../types';

// Map RestaurantResponse DTO to UI Restaurant
export const mapRestaurantResponseToRestaurant = (res: RestaurantResponse): Restaurant => {
  return {
    restaurantGuid: res.restaurantGuid,
    name: res.name || 'Restaurant',
    description: res.description || '',
    imageUrl: res.imageUrl || 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600&auto=format&fit=crop&q=80',
    bannerUrl: res.imageUrl || 'https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=1200&auto=format&fit=crop&q=80',
    city: res.city || 'Bangalore',
    address: `${res.addressLine1}${res.addressLine2 ? ', ' + res.addressLine2 : ''}, ${res.city}`,
    rating: 4.5,
    totalRatings: 120,
    deliveryTimeMins: 30,
    distanceKm: 2.5,
    costForTwo: 450,
    cuisines: ['North Indian', 'Multi-Cuisine'],
    isOpen: res.isActive ?? true,
    openingHours: `${res.openingTime || '10:00 AM'} - ${res.closingTime || '10:00 PM'}`,
    status: res.approvalStatus === 'APPROVED' ? 'APPROVED' : 'PENDING',
    ownerEmail: res.email,
    minOrderValue: 100,
  };
};

// Map MenuCategoryResponse DTO to UI MenuCategory
export const mapMenuCategoryResponseToMenuCategory = (res: MenuCategoryResponse): MenuCategory => {
  return {
    categoryGuid: res.menuCategoryGuid,
    restaurantGuid: res.menuGuid,
    name: res.name,
    description: res.description,
    displayOrder: res.displayOrder || 1,
  };
};

// Map FoodItemResponse DTO to UI FoodItem
export const mapFoodItemResponseToFoodItem = (
  res: FoodItemResponse,
  restaurantGuid: string = ''
): FoodItem => {
  return {
    itemGuid: res.foodItemGuid,
    restaurantGuid: restaurantGuid,
    categoryGuid: res.menuCategoryGuid,
    name: res.name,
    description: res.description || '',
    price: res.price || 0,
    imageUrl: res.imageUrl || 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=80',
    isVeg: true,
    isAvailable: res.isActive ?? true,
    rating: 4.5,
    preparationTimeMins: 15,
  };
};

// Map CartResponse DTO to UI Cart
export const mapCartResponseToCart = (res: CartResponse): Cart => {
  const items: CartItem[] = (res.items || []).map((ci: CartItemResponse) => ({
    cartItemGuid: ci.cartItemGuid,
    foodItem: {
      itemGuid: ci.foodItemGuid,
      restaurantGuid: res.restaurantGuid || '',
      categoryGuid: '',
      name: ci.foodItemName,
      description: '',
      price: ci.price,
      imageUrl: 'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=80',
      isVeg: true,
      isAvailable: true,
    },
    quantity: ci.quantity,
  }));

  if (items.length === 0) {
    return {
      restaurant: null,
      items: [],
      itemTotal: 0,
      taxAmount: 0,
      grandTotal: 0,
      deliveryFee: 0,
      platformFee: 0,
      discountAmount: 0,
    };
  }

  const itemTotal = res.totalAmount || items.reduce((sum, ci) => sum + ci.foodItem.price * ci.quantity, 0);
  const taxAmount = Math.round(itemTotal * 0.05 * 10) / 10;
  const grandTotal = Math.round((itemTotal + taxAmount) * 100) / 100;

  const cartRestaurant: Restaurant | null = res.restaurantGuid
    ? {
        restaurantGuid: res.restaurantGuid,
        name: res.restaurantName || 'Restaurant',
        description: '',
        imageUrl:
          'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600&auto=format&fit=crop&q=80',
        city: 'Bangalore',
        address: 'Bangalore',
        rating: 4.5,
        totalRatings: 100,
        deliveryTimeMins: 30,
        distanceKm: 2.0,
        costForTwo: 500,
        cuisines: ['Multi-Cuisine'],
        isOpen: true,
        openingHours: '10:00 AM - 10:00 PM',
        status: 'APPROVED',
      }
    : null;

  return {
    restaurant: cartRestaurant,
    items,
    itemTotal,
    taxAmount,
    grandTotal,
    deliveryFee: 0,
    platformFee: 0,
    discountAmount: 0,
  };
};

// Map AddressResponse DTO to UI Address
export const mapAddressResponseToAddress = (res: AddressResponse): Address => {
  const addressType = res.addressType || 'HOME';
  return {
    addressGuid: res.addressGuid,
    addressType,
    label: addressType,
    street: `${res.addressLine1}${res.addressLine2 ? ', ' + res.addressLine2 : ''}`,
    addressLine1: res.addressLine1,
    addressLine2: res.addressLine2 || '',
    landmark: res.landmark,
    city: res.city,
    state: res.state,
    pincode: res.pinCode,
    pinCode: res.pinCode,
    isActive: res.isActive,
    isDefault: res.isActive,
  };
};

// Map OrderResponse DTO to UI Order
export const mapOrderResponseToOrder = (res: OrderResponse): Order => {
  const items: OrderItem[] = (res.items || []).map((oi: OrderItemResponse) => ({
    itemGuid: oi.orderItemGuid,
    name: oi.foodItemName,
    price: oi.unitPrice,
    quantity: oi.quantity,
    isVeg: true,
  }));

  return {
    orderGuid: res.orderGuid,
    orderNumber: res.orderNumber,
    userGuid: '',
    userName: 'Customer',
    userPhone: '',
    restaurantGuid: res.restaurantGuid,
    restaurantName: res.restaurantName,
    restaurantAddress: `${res.deliveryCity || ''}`,
    restaurantImage: 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=300&auto=format&fit=crop&q=80',
    items,
    itemTotal: res.subtotal || 0,
    deliveryFee: 0,
    platformFee: 0,
    taxAmount: res.taxAmount || 0,
    discountAmount: 0,
    grandTotal: res.totalAmount || 0,
    status: (res.status as any) || 'PLACED',
    paymentMethod: 'UPI',
    paymentStatus: 'SUCCESS',
    deliveryAddress: {
      addressGuid: res.orderGuid || '',
      label: 'Home',
      street: `${res.deliveryAddressLine1 || ''}${res.deliveryAddressLine2 ? ', ' + res.deliveryAddressLine2 : ''}`,
      landmark: res.deliveryLandmark,
      city: res.deliveryCity || '',
      pincode: res.deliveryPinCode || '',
    },
    createdAt: res.orderedOn || new Date().toISOString(),
    estimatedDeliveryTime: '30-35 mins',
  };
};

// Map UserResponse DTO to UI User
export const mapUserResponseToUser = (res: UserResponse): User => {
  return {
    userGuid: res.userGuid,
    name: res.name,
    email: res.email,
    phone: res.phone,
    role: res.role as any,
  };
};
