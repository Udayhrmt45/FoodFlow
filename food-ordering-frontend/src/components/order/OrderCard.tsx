import type { FC } from 'react';
import { Link } from 'react-router-dom';
import styled from 'styled-components';
import type { Order } from '../../types';
import { theme } from '../../styles/GlobalStyles';
import { OrderStatusBadge, VegNonVegBadge } from '../common/Badge';

interface OrderCardProps {
  order: Order;
}

const Card = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
  display: flex;
  flex-direction: column;
  gap: 16px;
  transition: ${theme.transitions.default};

  &:hover {
    border-color: ${theme.colors.border};
    box-shadow: ${theme.shadows.md};
  }
`;

const HeaderRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid ${theme.colors.borderLight};
`;

const RestaurantInfo = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
`;

const RestImage = styled.img`
  width: 48px;
  height: 48px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
`;

const RestName = styled.h4`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const OrderDate = styled.div`
  font-size: 12px;
  color: ${theme.colors.textMuted};
`;

const OrderIdText = styled.span`
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.secondary};
`;

const ItemsList = styled.div`
  display: flex;
  flex-direction: column;
  gap: 8px;
`;

const ItemRow = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: ${theme.colors.text};
`;

const ItemQty = styled.span`
  font-weight: 700;
  color: ${theme.colors.primary};
`;

const FooterRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding-top: 14px;
  border-top: 1px dashed ${theme.colors.borderLight};
`;

const TotalAmount = styled.div`
  font-size: 15px;
  font-weight: 800;
  color: ${theme.colors.text};

  span {
    font-size: 13px;
    font-weight: 500;
    color: ${theme.colors.textMuted};
  }
`;

const ActionGroup = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
`;

const ActionLink = styled(Link)<{ $primary?: boolean }>`
  padding: 6px 14px;
  font-size: 13px;
  font-weight: 700;
  border-radius: ${theme.radii.md};
  background-color: ${(props) => (props.$primary ? theme.colors.primary : theme.colors.borderLight)};
  color: ${(props) => (props.$primary ? '#ffffff' : theme.colors.text)};
  transition: ${theme.transitions.default};

  &:hover {
    background-color: ${(props) => (props.$primary ? theme.colors.primaryHover : theme.colors.border)};
  }
`;

export const OrderCard: FC<OrderCardProps> = ({ order }) => {
  const isLive = ['PLACED', 'ACCEPTED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY'].includes(
    order.status
  );

  return (
    <Card>
      <HeaderRow>
        <RestaurantInfo>
          {order.restaurantImage && (
            <RestImage src={order.restaurantImage} alt={order.restaurantName} />
          )}
          <div>
            <RestName>{order.restaurantName}</RestName>
            <OrderDate>
              Ordered on {new Date(order.createdAt).toLocaleDateString()} at{' '}
              {new Date(order.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
            </OrderDate>
          </div>
        </RestaurantInfo>

        <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
          <OrderIdText>#{order.orderNumber || order.orderGuid}</OrderIdText>
          <OrderStatusBadge status={order.status} />
        </div>
      </HeaderRow>

      <ItemsList>
        {order.items.map((it, idx) => (
          <ItemRow key={idx}>
            <VegNonVegBadge isVeg={it.isVeg} />
            <span>{it.name}</span>
            <ItemQty>× {it.quantity}</ItemQty>
          </ItemRow>
        ))}
      </ItemsList>

      <FooterRow>
        <TotalAmount>
          <span>Total Paid: </span>₹{order.grandTotal}
        </TotalAmount>

        <ActionGroup>
          {isLive && (
            <ActionLink to={`/tracking/${order.orderGuid}`} $primary>
              🚴 Track Live
            </ActionLink>
          )}
          <ActionLink to={`/orders/${order.orderGuid}`}>
            View Details
          </ActionLink>
          <ActionLink to={`/invoice/${order.orderGuid}`}>
            🧾 Invoice
          </ActionLink>
        </ActionGroup>
      </FooterRow>
    </Card>
  );
};
