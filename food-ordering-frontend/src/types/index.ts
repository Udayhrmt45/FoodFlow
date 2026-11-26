export * from './api';

export type UserRole = 'CUSTOMER' | 'RESTAURANT_OWNER' | 'ADMIN';

export interface User {
  userGuid: string;
  name: string;
  email: string;
  phone: string;
  role: UserRole;
  restaurantGuid?: string; // If role is RESTAURANT_OWNER
}

export type RestaurantStatus = 'PENDING' | 'APPROVED' | 'REJECTED' | 'SUSPENDED';

export interface Restaurant {
  restaurantGuid: string;
  name: string;
  description: string;
  imageUrl: string;
  bannerUrl?: string;
  city: string;
  address: string;
  rating: number;
  totalRatings: number;
  deliveryTimeMins: number;
  distanceKm: number;
  costForTwo: number;
  cuisines: string[];
  isVegOnly?: boolean;
  isOpen: boolean;
  openingHours: string;
  status: RestaurantStatus;
  ownerEmail?: string;
  minOrderValue?: number;
}

export interface MenuCategory {
  categoryGuid: string;
  restaurantGuid: string;
  name: string;
  description?: string;
  displayOrder: number;
}

export interface FoodItem {
  itemGuid: string;
  restaurantGuid: string;
  categoryGuid: string;
  name: string;
  description: string;
  price: number;
  imageUrl: string;
  isVeg: boolean;
  isBestSeller?: boolean;
  isAvailable: boolean;
  rating?: number;
  totalRatings?: number;
  preparationTimeMins?: number;
  spicyLevel?: 'Mild' | 'Medium' | 'Hot' | 'Extra Hot';
}

export interface CartItem {
  cartItemGuid?: string;
  foodItem: FoodItem;
  quantity: number;
  specialInstructions?: string;
}

export interface Cart {
  restaurant: Restaurant | null;
  items: CartItem[];
  itemTotal: number;
  taxAmount: number;
  grandTotal: number;
  deliveryFee?: number;
  platformFee?: number;
  discountAmount?: number;
  couponCode?: string;
}

export type OrderStatus =
  | 'PLACED'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'PREPARING'
  | 'READY'
  | 'OUT_FOR_DELIVERY'
  | 'DELIVERED'
  | 'CANCELLED';

export type PaymentMethod = 'UPI' | 'CARD' | 'NETBANKING' | 'COD';

export type PaymentStatus = 'PENDING' | 'SUCCESS' | 'FAILED';

export interface Address {
  addressGuid: string;
  addressType?: 'HOME' | 'WORK' | 'OTHER';
  label: 'Home' | 'Work' | 'Other' | 'HOME' | 'WORK' | 'OTHER';
  street: string;
  addressLine1?: string;
  addressLine2?: string;
  landmark?: string;
  city: string;
  state?: string;
  pincode: string;
  pinCode?: string;
  isActive?: boolean;
  isDefault?: boolean;
}

export interface OrderItem {
  itemGuid: string;
  name: string;
  price: number;
  quantity: number;
  isVeg: boolean;
  imageUrl?: string;
}

export interface Order {
  orderGuid: string;
  orderNumber?: string;
  userGuid: string;
  userName: string;
  userPhone: string;
  restaurantGuid: string;
  restaurantName: string;
  restaurantAddress: string;
  restaurantImage: string;
  items: OrderItem[];
  itemTotal: number;
  deliveryFee: number;
  platformFee: number;
  taxAmount: number;
  discountAmount: number;
  grandTotal: number;
  status: OrderStatus;
  paymentMethod: PaymentMethod;
  paymentStatus: PaymentStatus;
  deliveryAddress: Address;
  orderNotes?: string;
  createdAt: string;
  estimatedDeliveryTime: string;
  deliveryPartner?: {
    name: string;
    phone: string;
    vehicleNumber: string;
    rating: number;
  };
}

export interface Invoice {
  invoiceNumber: string;
  invoiceDate: string;
  order: Order;
  restaurantGst?: string;
}
