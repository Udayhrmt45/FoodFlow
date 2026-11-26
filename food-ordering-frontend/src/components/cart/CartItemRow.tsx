import type { FC } from 'react';
import styled from 'styled-components';
import type { CartItem } from '../../types';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { VegNonVegBadge } from '../common/Badge';

interface CartItemRowProps {
  item: CartItem;
}

const Row = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid ${theme.colors.borderLight};

  &:last-child {
    border-bottom: none;
  }
`;

const ItemInfo = styled.div`
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
`;

const ItemName = styled.div`
  font-size: 14px;
  font-weight: 600;
  color: ${theme.colors.text};
`;

const ControlsGroup = styled.div`
  display: flex;
  align-items: center;
  gap: 16px;
`;

const QuantityControl = styled.div`
  display: flex;
  align-items: center;
  border: 1.5px solid ${theme.colors.veg};
  border-radius: ${theme.radii.sm};
  background-color: #ffffff;
`;

const QtyBtn = styled.button`
  padding: 4px 8px;
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.veg};
  transition: ${theme.transitions.default};

  &:hover {
    background-color: ${theme.colors.successLight};
  }
`;

const QtyText = styled.span`
  padding: 0 6px;
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.veg};
`;

const PriceText = styled.div`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.secondary};
  min-width: 60px;
  text-align: right;
`;

export const CartItemRow: FC<CartItemRowProps> = ({ item }) => {
  const { updateQuantity } = useApp();

  return (
    <Row>
      <ItemInfo>
        <VegNonVegBadge isVeg={item.foodItem.isVeg} />
        <ItemName>{item.foodItem.name}</ItemName>
      </ItemInfo>

      <ControlsGroup>
        <QuantityControl>
          <QtyBtn onClick={() => updateQuantity(item.foodItem.itemGuid, item.quantity - 1)}>
            −
          </QtyBtn>
          <QtyText>{item.quantity}</QtyText>
          <QtyBtn onClick={() => updateQuantity(item.foodItem.itemGuid, item.quantity + 1)}>
            +
          </QtyBtn>
        </QuantityControl>

        <PriceText>₹{item.foodItem.price * item.quantity}</PriceText>
      </ControlsGroup>
    </Row>
  );
};
