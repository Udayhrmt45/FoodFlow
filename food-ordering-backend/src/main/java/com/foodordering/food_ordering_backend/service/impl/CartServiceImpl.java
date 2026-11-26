package com.foodordering.food_ordering_backend.service.impl;

import com.foodordering.food_ordering_backend.dtos.request.CreateCartItemRequest;
import com.foodordering.food_ordering_backend.dtos.request.UpdateCartItemQuantityRequest;
import com.foodordering.food_ordering_backend.dtos.response.CartItemResponse;
import com.foodordering.food_ordering_backend.dtos.response.CartResponse;
import com.foodordering.food_ordering_backend.exception.BadRequestException;
import com.foodordering.food_ordering_backend.exception.ForbiddenException;
import com.foodordering.food_ordering_backend.exception.ResourceNotFoundException;
import com.foodordering.food_ordering_backend.model.Cart;
import com.foodordering.food_ordering_backend.model.CartItem;
import com.foodordering.food_ordering_backend.model.FoodItem;
import com.foodordering.food_ordering_backend.model.Menu;
import com.foodordering.food_ordering_backend.model.MenuCategory;
import com.foodordering.food_ordering_backend.model.Restaurant;
import com.foodordering.food_ordering_backend.security.AuthenticatedUser;
import com.foodordering.food_ordering_backend.repo.CartItemStore;
import com.foodordering.food_ordering_backend.repo.CartStore;
import com.foodordering.food_ordering_backend.repo.FoodItemStore;
import com.foodordering.food_ordering_backend.repo.MenuCategoryStore;
import com.foodordering.food_ordering_backend.repo.MenuStore;
import com.foodordering.food_ordering_backend.repo.RestaurantStore;
import com.foodordering.food_ordering_backend.service.CartService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class CartServiceImpl implements CartService {

    private final CartStore cartStore;
    private final CartItemStore cartItemStore;
    private final FoodItemStore foodItemStore;
    private final MenuCategoryStore menuCategoryStore;
    private final MenuStore menuStore;
    private final RestaurantStore restaurantStore;

    public CartServiceImpl(CartStore cartStore, CartItemStore cartItemStore, FoodItemStore foodItemStore,
            MenuCategoryStore menuCategoryStore, MenuStore menuStore, RestaurantStore restaurantStore) {
        this.cartStore = cartStore;
        this.cartItemStore = cartItemStore;
        this.foodItemStore = foodItemStore;
        this.menuCategoryStore = menuCategoryStore;
        this.menuStore = menuStore;
        this.restaurantStore = restaurantStore;
    }

    @Override
    public CartResponse getCart(AuthenticatedUser authenticatedUser) {

        Cart cart = cartStore.getCartByUserId(authenticatedUser.getUserId());

        if (cart == null) {
            return createEmptyCartResponse();
        }

        List<CartItem> cartItems = cartItemStore.getCartItemsByCartId(cart.getCartId());

        return buildCartResponse(cart, cartItems);
    }

    @Override
    public CartResponse addCartItem(CreateCartItemRequest request, AuthenticatedUser authenticatedUser) {

        FoodItem foodItem = foodItemStore.getFoodItemByGuid(request.getFoodItemGuid());

        if (foodItem == null) {
            throw new ResourceNotFoundException("Food item not found", "FOOD_ITEM_NOT_FOUND");
        }

        MenuCategory menuCategory = menuCategoryStore.getMenuCategoryById(foodItem.getMenuCategoryId());

        if (menuCategory == null) {
            throw new ResourceNotFoundException("Menu category not found", "MENU_CATEGORY_NOT_FOUND");
        }

        Menu menu = menuStore.getMenuByMenuId(menuCategory.getMenuId());

        if (menu == null) {
            throw new ResourceNotFoundException("Menu not found", "MENU_NOT_FOUND");
        }

        Restaurant restaurant = restaurantStore.getRestaurantById(menu.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        validateFoodItemAvailability(foodItem, menuCategory, menu, restaurant);

        Cart cart = cartStore.getCartByUserId(authenticatedUser.getUserId());

        if (cart == null) {
            cart = createCart(authenticatedUser, restaurant.getRestaurantId());
        } else {
            List<CartItem> existingCartItems = cartItemStore.getCartItemsByCartId(cart.getCartId());

            if (existingCartItems.isEmpty()) {
                cartStore.updateCartRestaurant(cart.getCartId(), restaurant.getRestaurantId(),
                        authenticatedUser.getUserId());
                cart.setRestaurantId(restaurant.getRestaurantId());
            } else {
                if (!cart.getRestaurantId().equals(restaurant.getRestaurantId())) {

                    throw new BadRequestException(
                            "Your cart contains items from another restaurant. "
                                    + "Please clear your cart before adding items "
                                    + "from this restaurant.",
                            "CART_RESTAURANT_MISMATCH");
                }
            }
        }

        CartItem existingCartItem = findCartItemByFoodItem(cart.getCartId(), foodItem.getFoodItemId());

        if (existingCartItem != null) {
            int newQuantity = existingCartItem.getQuantity() + request.getQuantity();

            existingCartItem.setQuantity(newQuantity);

            cartItemStore.updateCartItemQuantity(existingCartItem.getCartItemGuid(), newQuantity,
                    authenticatedUser.getUserId());

        } else {

            CartItem cartItem = new CartItem();

            cartItem.setCartItemGuid(generateGuid());
            cartItem.setCartId(cart.getCartId());
            cartItem.setFoodItemId(foodItem.getFoodItemId());
            cartItem.setQuantity(request.getQuantity());
            cartItem.setCreatedBy(authenticatedUser.getUserId());
            cartItem.setUpdatedBy(authenticatedUser.getUserId());

            cartItemStore.createCartItem(cartItem);
        }

        List<CartItem> cartItems = cartItemStore.getCartItemsByCartId(cart.getCartId());

        return buildCartResponse(cart, cartItems);
    }

    @Override
    public CartResponse updateCartItemQuantity(String cartItemGuid, UpdateCartItemQuantityRequest request,
            AuthenticatedUser authenticatedUser) {

        CartItem cartItem = getOwnedCartItem(cartItemGuid, authenticatedUser);

        cartItemStore.updateCartItemQuantity(cartItem.getCartItemGuid(), request.getQuantity(),
                authenticatedUser.getUserId());

        Cart cart = cartStore.getCartById(cartItem.getCartId());

        List<CartItem> cartItems = cartItemStore.getCartItemsByCartId(cart.getCartId());

        return buildCartResponse(cart, cartItems);
    }

    @Override
    public void removeCartItem(String cartItemGuid, AuthenticatedUser authenticatedUser) {

        CartItem cartItem = getOwnedCartItem(cartItemGuid, authenticatedUser);

        cartItemStore.deleteCartItem(cartItem.getCartItemGuid());
    }

    @Override
    public void clearCart(AuthenticatedUser authenticatedUser) {

        Cart cart = cartStore.getCartByUserId(authenticatedUser.getUserId());

        if (cart == null) {
            return;
        }

        cartItemStore.deleteCartItemsByCartId(cart.getCartId());
    }

    private Cart createCart(AuthenticatedUser authenticatedUser, Long restaurantId) {

        Cart cart = new Cart();

        cart.setCartGuid(generateGuid());
        cart.setUserId(authenticatedUser.getUserId());
        cart.setRestaurantId(restaurantId);
        cart.setCreatedBy(authenticatedUser.getUserId());
        cart.setUpdatedBy(authenticatedUser.getUserId());

        Long cartId = cartStore.createCart(cart);

        cart.setCartId(cartId);

        return cart;
    }

    private CartItem getOwnedCartItem(String cartItemGuid, AuthenticatedUser authenticatedUser) {

        CartItem cartItem = cartItemStore.getCartItemByGuid(cartItemGuid);

        if (cartItem == null) {
            throw new ResourceNotFoundException("Cart item not found", "CART_ITEM_NOT_FOUND");
        }

        Cart cart = cartStore.getCartById(cartItem.getCartId());

        if (cart == null) {
            throw new ResourceNotFoundException("Cart not found", "CART_NOT_FOUND");
        }

        if (!cart.getUserId().equals(authenticatedUser.getUserId())) {
            throw new ForbiddenException("You are not allowed to access this cart item", "CART_ITEM_ACCESS_DENIED");
        }

        return cartItem;
    }

    private CartItem findCartItemByFoodItem(Long cartId, Long foodItemId) {

        List<CartItem> cartItems = cartItemStore.getCartItemsByCartId(cartId);

        for (CartItem cartItem : cartItems) {
            if (cartItem.getFoodItemId().equals(foodItemId)) {
                return cartItem;
            }
        }

        return null;
    }

    private void validateFoodItemAvailability(FoodItem foodItem, MenuCategory menuCategory, Menu menu,
            Restaurant restaurant) {

        if (!restaurant.getIsActive()) {
            throw new BadRequestException("Restaurant is currently unavailable", "RESTAURANT_UNAVAILABLE");
        }

        if (!menu.getIsActive()) {
            throw new BadRequestException("Menu is currently unavailable", "MENU_UNAVAILABLE");
        }

        if (!menuCategory.getIsActive()) {
            throw new BadRequestException("Menu category is currently unavailable", "MENU_CATEGORY_UNAVAILABLE");
        }

        if (!foodItem.getIsActive()) {
            throw new BadRequestException("Food item is currently unavailable", "FOOD_ITEM_UNAVAILABLE");
        }
    }

    private CartResponse buildCartResponse(Cart cart, List<CartItem> cartItems) {

        Restaurant restaurant = restaurantStore.getRestaurantById(cart.getRestaurantId());

        if (restaurant == null) {
            throw new ResourceNotFoundException("Restaurant not found", "RESTAURANT_NOT_FOUND");
        }

        List<CartItemResponse> itemResponses = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            FoodItem foodItem = foodItemStore.getFoodItemById(cartItem.getFoodItemId());

            if (foodItem == null) {
                continue;
            }

            BigDecimal itemTotal = foodItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            CartItemResponse response = new CartItemResponse();

            response.setCartItemGuid(cartItem.getCartItemGuid());
            response.setFoodItemGuid(foodItem.getFoodItemGuid());
            response.setFoodItemName(foodItem.getName());
            response.setPrice(foodItem.getPrice());
            response.setQuantity(cartItem.getQuantity());
            response.setItemTotal(itemTotal);

            itemResponses.add(response);

            totalAmount = totalAmount.add(itemTotal);
        }

        CartResponse response = new CartResponse();

        response.setCartGuid(cart.getCartGuid());
        response.setRestaurantGuid(restaurant.getRestaurantGuid());
        response.setRestaurantName(restaurant.getName());
        response.setItems(itemResponses);
        response.setTotalAmount(totalAmount);

        return response;
    }

    private CartResponse createEmptyCartResponse() {

        CartResponse response = new CartResponse();

        response.setCartGuid(null);
        response.setRestaurantGuid(null);
        response.setRestaurantName(null);
        response.setItems(new ArrayList<>());
        response.setTotalAmount(BigDecimal.ZERO);

        return response;
    }

    private String generateGuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
