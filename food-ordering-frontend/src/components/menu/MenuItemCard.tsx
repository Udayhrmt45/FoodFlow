import type { FC } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import type { FoodItem, Restaurant } from '../../types';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { VegNonVegBadge, Tag } from '../common/Badge';

interface MenuItemCardProps {
  item: FoodItem;
  restaurant: Restaurant;
}

const CardContainer = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  padding: 20px 22px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  transition: ${theme.transitions.default};
  height: 100%;
  min-height: 160px;

  &:hover {
    border-color: ${theme.colors.border};
    box-shadow: ${theme.shadows.md};
  }

  @media (max-width: 600px) {
    padding: 16px;
    gap: 14px;
  }
`;

const InfoCol = styled.div`
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
`;

const BadgeRow = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  flex-wrap: wrap;
`;

const ItemName = styled.h4`
  font-size: 17px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 6px;
  line-height: 1.35;
  word-break: break-word;
`;

const PriceRow = styled.div`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.secondary};
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
`;

const ItemRating = styled.span`
  font-size: 12px;
  font-weight: 700;
  color: #16a34a;
  background-color: #f0fdf4;
  border: 1px solid #bbf7d0;
  padding: 2px 7px;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  gap: 3px;
`;

const Description = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  line-height: 1.55;
  margin-top: auto;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
`;

const ImageCol = styled.div`
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  width: 132px;
  flex-shrink: 0;
  padding-bottom: 14px;
`;

const FoodImage = styled.img`
  width: 132px;
  height: 110px;
  object-fit: cover;
  border-radius: ${theme.radii.lg};
  background-color: #f1f5f9;
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
`;

const ActionWrapper = styled.div`
  position: absolute;
  bottom: 0px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: ${theme.shadows.md};
  border-radius: ${theme.radii.sm};
  overflow: hidden;
  background: #ffffff;
`;

const AddButton = styled.button`
  background-color: #ffffff;
  color: ${theme.colors.veg};
  border: 1.5px solid ${theme.colors.veg};
  padding: 7px 22px;
  font-size: 13px;
  font-weight: 800;
  border-radius: ${theme.radii.sm};
  transition: ${theme.transitions.default};
  cursor: pointer;
  letter-spacing: 0.5px;

  &:hover {
    background-color: ${theme.colors.veg};
    color: #ffffff;
  }
`;

const QuantityControl = styled.div`
  display: flex;
  align-items: center;
  background-color: ${theme.colors.veg};
  color: #ffffff;
  border-radius: ${theme.radii.sm};
`;

const QtyBtn = styled.button`
  background: transparent;
  color: #ffffff;
  font-size: 14px;
  font-weight: 800;
  padding: 6px 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;

  &:hover {
    background-color: rgba(0, 0, 0, 0.15);
  }
`;

const QtyNumber = styled.span`
  font-size: 13px;
  font-weight: 800;
  padding: 0 8px;
`;

const OutOfStock = styled.div`
  font-size: 11px;
  font-weight: 700;
  color: ${theme.colors.danger};
  background: ${theme.colors.dangerLight};
  padding: 4px 8px;
  border-radius: 4px;
  white-space: nowrap;
`;

export const MenuItemCard: FC<MenuItemCardProps> = ({ item, restaurant }) => {
  const { cart, addToCart, updateQuantity, isAuthenticated } = useApp();
  const navigate = useNavigate();

  const cartItem = cart.items.find((ci) => ci.foodItem.itemGuid === item.itemGuid);
  const quantity = cartItem ? cartItem.quantity : 0;

  const handleAdd = () => {
    if (!isAuthenticated) {
      navigate('/login', {
        state: {
          pendingItem: item,
          restaurant: restaurant,
        },
      });
      return;
    }
    addToCart(item, restaurant);
  };

  return (
    <CardContainer>
      <InfoCol>
        <BadgeRow>
          <VegNonVegBadge isVeg={item.isVeg} />
          {item.isBestSeller && <Tag variant="warning">★ Bestseller</Tag>}
          {item.spicyLevel && <Tag variant="primary">🌶️ {item.spicyLevel}</Tag>}
        </BadgeRow>

        <ItemName>{item.name}</ItemName>

        <PriceRow>
          <span>₹{item.price}</span>
          {item.rating && <ItemRating>★ {item.rating}</ItemRating>}
        </PriceRow>

        <Description>{item.description}</Description>
      </InfoCol>

      <ImageCol>
        <FoodImage src={item.imageUrl} alt={item.name} loading="lazy" />

        <ActionWrapper>
          {!item.isAvailable ? (
            <OutOfStock>Out of Stock</OutOfStock>
          ) : quantity > 0 ? (
            <QuantityControl>
              <QtyBtn onClick={() => updateQuantity(item.itemGuid, quantity - 1)}>−</QtyBtn>
              <QtyNumber>{quantity}</QtyNumber>
              <QtyBtn onClick={handleAdd}>+</QtyBtn>
            </QuantityControl>
          ) : (
            <AddButton onClick={handleAdd}>ADD</AddButton>
          )}
        </ActionWrapper>
      </ImageCol>
    </CardContainer>
  );
};
