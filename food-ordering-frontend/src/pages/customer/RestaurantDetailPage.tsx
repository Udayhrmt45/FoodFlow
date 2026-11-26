import { useState, useMemo, useEffect, type FC } from "react";
import { useParams, Link, useNavigate } from "react-router-dom";
import styled from "styled-components";
import { useApp } from "../../context/AppContext";
import { theme } from "../../styles/GlobalStyles";
import { MenuItemCard } from "../../components/menu/MenuItemCard";
import { EmptyState } from "../../components/common/EmptyState";
import { Button } from "../../components/common/Button";
import { restaurantApi } from "../../api/restaurantApi";
import { menuApi } from "../../api/menuApi";
import { menuCategoryApi } from "../../api/menuCategoryApi";
import { foodItemApi } from "../../api/foodItemApi";
import {
  mapRestaurantResponseToRestaurant,
  mapMenuCategoryResponseToMenuCategory,
  mapFoodItemResponseToFoodItem,
} from "../../utils/mappers";
import type { Restaurant, MenuCategory, FoodItem } from "../../types";

const PageContainer = styled.div`
  max-width: 1240px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const BackLink = styled(Link)`
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.textMuted};
  margin-bottom: 16px;
  transition: ${theme.transitions.default};

  &:hover {
    color: ${theme.colors.primary};
  }
`;

const RestaurantHeaderCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  overflow: hidden;
  box-shadow: ${theme.shadows.md};
  margin-bottom: 32px;
`;

const BannerImage = styled.img`
  width: 100%;
  height: 240px;
  object-fit: cover;
`;

const HeaderBody = styled.div`
  padding: 24px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 20px;
`;

const MainInfo = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  max-width: 650px;
`;

const Title = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const CuisineLine = styled.div`
  font-size: 14px;
  color: ${theme.colors.textMuted};
  font-weight: 500;
`;

const AddressLine = styled.div`
  font-size: 13px;
  color: ${theme.colors.textLight};
`;

const MetaStatsRow = styled.div`
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: 8px;
  font-size: 13px;
  font-weight: 600;
  color: ${theme.colors.text};
  flex-wrap: wrap;
`;

const MenuControlsRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 28px;
  padding: 14px 20px;
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.sm};
`;

const SearchInput = styled.input`
  padding: 10px 18px;
  border-radius: ${theme.radii.full};
  border: 1px solid ${theme.colors.border};
  width: 320px;
  font-size: 13px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }

  @media (max-width: 600px) {
    width: 100%;
  }
`;

const CategorySection = styled.div`
  margin-bottom: 40px;
`;

const CategoryTitle = styled.h2`
  font-size: 22px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 6px;
`;

const CategoryDesc = styled.p`
  font-size: 14px;
  color: ${theme.colors.textMuted};
  margin-bottom: 18px;
`;

const ItemsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 22px;

  @media (max-width: 860px) {
    grid-template-columns: 1fr;
    gap: 16px;
  }
`;

const FloatingCartBar = styled.div`
  position: fixed;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: calc(100% - 40px);
  max-width: 600px;
  background-color: ${theme.colors.secondary};
  color: #ffffff;
  padding: 14px 20px;
  border-radius: ${theme.radii.full};
  box-shadow: ${theme.shadows.xl};
  display: flex;
  align-items: center;
  justify-content: space-between;
  z-index: 99;
  animation: slideUp 0.3s ease-out;

  @keyframes slideUp {
    from {
      transform: translate(-50%, 100%);
    }
    to {
      transform: translate(-50%, 0);
    }
  }
`;

const CartBarInfo = styled.div`
  display: flex;
  flex-direction: column;
`;

const CartBarCount = styled.div`
  font-size: 12px;
  color: #94a3b8;
  font-weight: 600;
`;

const CartBarTotal = styled.div`
  font-size: 16px;
  font-weight: 800;
`;

const LoadingState = styled.div`
  text-align: center;
  padding: 60px 20px;
  font-size: 16px;
  color: ${theme.colors.textMuted};
`;

export const RestaurantDetailPage: FC = () => {
  const { restaurantGuid } = useParams<{ restaurantGuid: string }>();
  const { cart } = useApp();
  const navigate = useNavigate();

  const [searchMenuQuery, setSearchMenuQuery] = useState("");
  const [backendRestaurant, setBackendRestaurant] = useState<Restaurant | null>(
    null,
  );
  const [backendCategories, setBackendCategories] = useState<MenuCategory[]>(
    [],
  );
  const [backendItems, setBackendItems] = useState<FoodItem[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchRestaurantDetailsAndMenu = async () => {
    if (!restaurantGuid) {
      setLoading(false);
      setError("No restaurant specified.");
      return;
    }
    setLoading(true);
    setError(null);
    try {
      // Fetch restaurant details
      const restRes = await restaurantApi.getRestaurantByGuid(restaurantGuid);
      if (restRes.success && restRes.data) {
        setBackendRestaurant(mapRestaurantResponseToRestaurant(restRes.data));
      } else {
        setBackendRestaurant(null);
      }

      // Fetch restaurant menu
      const menuRes = await menuApi.getMenuByRestaurantGuid(restaurantGuid);
      if (menuRes.success && menuRes.data) {
        const menuGuid = menuRes.data.menuGuid;
        // Fetch menu categories
        const catRes =
          await menuCategoryApi.getMenuCategoriesByMenuGuid(menuGuid);
        if (catRes.success && catRes.data) {
          const mappedCats = catRes.data.map(
            mapMenuCategoryResponseToMenuCategory,
          );
          setBackendCategories(mappedCats);

          // Fetch food items for each category
          const itemsAcc: FoodItem[] = [];
          for (const catDto of catRes.data) {
            const itemRes = await foodItemApi.getFoodItemsByMenuCategoryGuid(
              catDto.menuCategoryGuid,
            );
            if (itemRes.success && itemRes.data) {
              const mappedItems = itemRes.data.map((i) =>
                mapFoodItemResponseToFoodItem(i, restaurantGuid),
              );
              itemsAcc.push(...mappedItems);
            }
          }
          setBackendItems(itemsAcc);
        } else {
          setBackendCategories([]);
          setBackendItems([]);
        }
      } else {
        setBackendCategories([]);
        setBackendItems([]);
      }
    } catch (err: any) {
      console.error("Error fetching restaurant details or menu", err);
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to load restaurant details or menu.";
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRestaurantDetailsAndMenu();
  }, [restaurantGuid]);

  const restaurant = backendRestaurant;
  const categories = backendCategories;
  const items = backendItems;

  const filteredItems = useMemo(() => {
    return items.filter((item) => {
      if (searchMenuQuery.trim()) {
        const q = searchMenuQuery.toLowerCase();
        const matchesName = item.name.toLowerCase().includes(q);
        const matchesDesc = item.description.toLowerCase().includes(q);
        if (!matchesName && !matchesDesc) return false;
      }
      return true;
    });
  }, [items, searchMenuQuery]);

  if (loading && !restaurant) {
    return (
      <PageContainer>
        <LoadingState>Loading restaurant menu...</LoadingState>
      </PageContainer>
    );
  }

  if (!restaurant) {
    return (
      <PageContainer>
        <EmptyState
          icon={error ? "⚠️" : "🏪"}
          title={error ? "Failed to Load Restaurant" : "Restaurant Not Found"}
          description={
            error ||
            "The restaurant you are looking for does not exist or has been removed."
          }
          actionText={error ? "Retry" : "Back to Restaurants"}
          onAction={() =>
            error ? fetchRestaurantDetailsAndMenu() : navigate("/restaurants")
          }
        />
      </PageContainer>
    );
  }

  const isCurrentRestaurantInCart =
    cart.restaurant?.restaurantGuid === restaurant.restaurantGuid;
  const cartItemCount = isCurrentRestaurantInCart
    ? cart.items.reduce((sum, item) => sum + item.quantity, 0)
    : 0;

  return (
    <PageContainer>
      <BackLink to="/restaurants">← Back to all restaurants</BackLink>

      <RestaurantHeaderCard>
        <BannerImage
          src={restaurant.bannerUrl || restaurant.imageUrl}
          alt={restaurant.name}
        />
        <HeaderBody>
          <MainInfo>
            <Title>{restaurant.name}</Title>
            <CuisineLine>{restaurant.cuisines.join(", ")}</CuisineLine>
            <AddressLine>{restaurant.address}</AddressLine>

            <MetaStatsRow>
              <span>⏱️ {restaurant.deliveryTimeMins} mins</span>
              <span>•</span>
              <span>🕒 {restaurant.openingHours}</span>
            </MetaStatsRow>
          </MainInfo>
        </HeaderBody>
      </RestaurantHeaderCard>

      {/* Menu Filters */}
      <MenuControlsRow>
        <SearchInput
          type="text"
          placeholder="Search in menu..."
          value={searchMenuQuery}
          onChange={(e) => setSearchMenuQuery(e.target.value)}
        />
      </MenuControlsRow>

      {/* Menu Categories */}
      {items.length === 0 ? (
        <EmptyState
          icon="🍲"
          title="Menu Not Available"
          description="This restaurant currently has no menu items listed."
          actionText="Back to Restaurants"
          onAction={() => navigate("/restaurants")}
        />
      ) : filteredItems.length === 0 ? (
        <EmptyState
          icon="🔍"
          title="No Dishes Found"
          description="No food items match your current filter."
          actionText="Reset Filter"
          onAction={() => {
            setSearchMenuQuery("");
          }}
        />
      ) : categories.length === 0 ? (
        <CategorySection>
          <CategoryTitle>Menu Items ({filteredItems.length})</CategoryTitle>
          <ItemsGrid>
            {filteredItems.map((item) => (
              <MenuItemCard
                key={item.itemGuid}
                item={item}
                restaurant={restaurant}
              />
            ))}
          </ItemsGrid>
        </CategorySection>
      ) : (
        categories.map((cat) => {
          const categoryItems = filteredItems.filter(
            (i) => i.categoryGuid === cat.categoryGuid || !i.categoryGuid,
          );
          if (categoryItems.length === 0) return null;

          return (
            <CategorySection key={cat.categoryGuid} id={cat.categoryGuid}>
              <CategoryTitle>
                {cat.name} ({categoryItems.length})
              </CategoryTitle>
              {cat.description && (
                <CategoryDesc>{cat.description}</CategoryDesc>
              )}

              <ItemsGrid>
                {categoryItems.map((item) => (
                  <MenuItemCard
                    key={item.itemGuid}
                    item={item}
                    restaurant={restaurant}
                  />
                ))}
              </ItemsGrid>
            </CategorySection>
          );
        })
      )}

      {cartItemCount > 0 && isCurrentRestaurantInCart && (
        <FloatingCartBar>
          <CartBarInfo>
            <CartBarCount>
              {cartItemCount} {cartItemCount === 1 ? "item" : "items"} added
            </CartBarCount>
            <CartBarTotal>₹{cart.itemTotal} plus taxes</CartBarTotal>
          </CartBarInfo>

          <Button size="sm" onClick={() => navigate("/cart")}>
            View Cart ➔
          </Button>
        </FloatingCartBar>
      )}
    </PageContainer>
  );
};
