// API Response Wrapper & DTO types matching food_ordering_api_contracts.txt

export interface ApiResponse<T = any> {
  success: boolean;
  message: string;
  data: T;
}

export interface ErrorResponse {
  success: false;
  message: string;
  errorCode: string;
  timestamp: string;
}

// Authentication DTOs
export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  userGuid: string;
  name: string;
  email: string;
  phone: string;
  roleId: number;
  role: 'CUSTOMER' | 'RESTAURANT_OWNER' | 'ADMIN';
}

// User DTOs
export interface UserRegisterRequest {
  name: string;
  email: string;
  password: string;
  phone: string;
}

export interface UserResponse {
  userGuid: string;
  name: string;
  email: string;
  phone: string;
  roleId: number;
  role: 'CUSTOMER' | 'RESTAURANT_OWNER' | 'ADMIN';
}

export interface UserUpdateRequest {
  name: string;
  phone: string;
}

// Restaurant DTOs
export interface RestaurantRequest {
  name: string;
  description: string;
  imageUrl: string;
  phone: string;
  email: string;
  addressLine1: string;
  addressLine2?: string;
  city: string;
  state: string;
  pinCode: string;
  openingTime: string; // e.g. "10:00:00"
  closingTime: string; // e.g. "22:00:00"
}

export interface RestaurantResponse {
  restaurantGuid: string;
  ownerUserId: number;
  name: string;
  description: string;
  imageUrl: string;
  phone: string;
  email: string;
  addressLine1: string;
  addressLine2: string;
  city: string;
  state: string;
  pinCode: string;
  openingTime: string;
  closingTime: string;
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  isActive: boolean;
}

// Menu DTOs
export interface MenuRequest {
  restaurantGuid?: string;
  name: string;
  description?: string;
}

export interface MenuResponse {
  menuGuid: string;
  restaurantGuid: string;
  name: string;
  description: string;
  isActive: boolean;
}

// Menu Category DTOs
export interface MenuCategoryRequest {
  menuGuid?: string;
  name: string;
  description?: string;
  displayOrder?: number;
}

export interface MenuCategoryResponse {
  menuCategoryGuid: string;
  menuGuid: string;
  name: string;
  description: string;
  displayOrder: number;
  isActive: boolean;
}

// Food Item DTOs
export interface FoodItemRequest {
  menuCategoryGuid?: string;
  name: string;
  description?: string;
  imageUrl?: string;
  price: number;
  foodCategoryGuids?: string[];
}

export interface FoodItemResponse {
  foodItemGuid: string;
  menuCategoryGuid: string;
  name: string;
  description: string;
  imageUrl: string;
  price: number;
  isActive: boolean;
}

// Global Food Category DTOs
export interface FoodCategoryRequest {
  name: string;
  description?: string;
  imageUrl?: string;
  displayOrder?: number;
  isActive?: boolean;
}

export interface FoodCategoryResponse {
  categoryGuid: string;
  name: string;
  description: string;
  imageUrl: string;
  displayOrder: number;
  isActive: boolean;
  isDeleted?: boolean;
}

// Cart DTOs
export interface CartItemRequest {
  foodItemGuid: string;
  quantity: number;
}

export interface CartItemUpdateRequest {
  quantity: number;
}

export interface CartItemResponse {
  cartItemGuid: string;
  foodItemGuid: string;
  foodItemName: string;
  price: number;
  quantity: number;
  itemTotal: number;
}

export interface CartResponse {
  cartGuid: string;
  restaurantGuid: string;
  restaurantName: string;
  items: CartItemResponse[];
  totalAmount: number;
}

// Address DTOs
export type AddressType = 'HOME' | 'WORK' | 'OTHER';

export interface AddressRequest {
  addressType?: AddressType;
  addressLine1: string;
  addressLine2?: string;
  landmark?: string;
  city: string;
  state: string;
  pinCode: string;
}

export interface AddressResponse {
  addressGuid: string;
  addressType?: AddressType;
  addressLine1: string;
  addressLine2: string;
  landmark: string;
  city: string;
  state: string;
  pinCode: string;
  isActive: boolean;
}

// Order DTOs
export interface CheckoutRequest {
  addressGuid: string;
}

export interface OrderItemResponse {
  orderItemGuid: string;
  foodItemName: string;
  unitPrice: number;
  quantity: number;
  totalPrice: number;
}

export interface OrderResponse {
  orderGuid: string;
  orderNumber: string;
  restaurantGuid: string;
  restaurantName: string;
  status: string;
  deliveryAddressLine1: string;
  deliveryAddressLine2: string;
  deliveryLandmark: string;
  deliveryCity: string;
  deliveryState: string;
  deliveryPinCode: string;
  subtotal: number;
  taxAmount: number;
  totalAmount: number;
  orderedOn: string;
  items: OrderItemResponse[];
}

export interface OrderStatusUpdateRequest {
  status: string;
}

// Payment DTOs
export interface PaymentRequest {
  orderGuid: string;
  paymentMethod: string;
}

export interface PaymentResponse {
  paymentGuid: string;
  orderGuid: string;
  amount: number;
  paymentMethod: string;
  paymentStatus: string;
  paymentDate: string;
  failureReason: string | null;
  invoiceGuid?: string;
}

// Invoice DTOs
export interface InvoiceResponse {
  invoiceGuid?: string;
  invoiceNumber?: string;
  invoiceDate?: string;
  orderGuid?: string;
  totalAmount?: number;
  taxAmount?: number;
  order?: OrderResponse;
  restaurantGst?: string;
}

// Restaurant Dashboard DTOs
export interface RestaurantDashboardSummary {
  activeOrders: number;
  totalLifetimeOrders: number;
  totalRevenue: number;
}

