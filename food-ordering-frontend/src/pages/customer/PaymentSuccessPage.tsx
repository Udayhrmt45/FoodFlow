import type { FC } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';

const SuccessContainer = styled.div`
  max-width: 600px;
  margin: 40px auto;
  padding: 40px 32px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.lg};
  text-align: center;
`;

const CheckmarkCircle = styled.div`
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: ${theme.colors.successLight};
  color: ${theme.colors.veg};
  font-size: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid ${theme.colors.veg};
  animation: popIn 0.3s ease-out;

  @keyframes popIn {
    from {
      transform: scale(0.6);
      opacity: 0;
    }
    to {
      transform: scale(1);
      opacity: 1;
    }
  }
`;

const SuccessTitle = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 8px;
`;

const SuccessSubtitle = styled.p`
  font-size: 14px;
  color: ${theme.colors.textMuted};
  margin-bottom: 24px;
`;

const OrderSummaryCard = styled.div`
  background-color: ${theme.colors.borderLight};
  border-radius: ${theme.radii.lg};
  padding: 20px;
  margin-bottom: 28px;
  text-align: left;
`;

const SummaryRow = styled.div`
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;

  &:last-child {
    margin-bottom: 0;
    font-weight: 700;
    font-size: 14px;
  }
`;

const ActionButtons = styled.div`
  display: flex;
  flex-direction: column;
  gap: 12px;
`;

export const PaymentSuccessPage: FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { getOrderById } = useApp();

  const orderGuid = searchParams.get('orderGuid') || '';
  const order = getOrderById(orderGuid);

  return (
    <SuccessContainer>
      <CheckmarkCircle>✓</CheckmarkCircle>
      <SuccessTitle>Order Placed Successfully!</SuccessTitle>
      <SuccessSubtitle>
        Your order has been sent to the kitchen. The restaurant is preparing your food.
      </SuccessSubtitle>

      {order && (
        <OrderSummaryCard>
          <SummaryRow>
            <span style={{ color: theme.colors.textMuted }}>Order ID:</span>
            <strong style={{ color: theme.colors.primary }}>{order.orderGuid}</strong>
          </SummaryRow>
          <SummaryRow>
            <span style={{ color: theme.colors.textMuted }}>Restaurant:</span>
            <strong>{order.restaurantName}</strong>
          </SummaryRow>
          <SummaryRow>
            <span style={{ color: theme.colors.textMuted }}>Estimated Delivery:</span>
            <strong>⏱️ {order.estimatedDeliveryTime}</strong>
          </SummaryRow>
          <SummaryRow>
            <span style={{ color: theme.colors.textMuted }}>Total Paid:</span>
            <strong>₹{order.grandTotal} ({order.paymentMethod})</strong>
          </SummaryRow>
        </OrderSummaryCard>
      )}

      <ActionButtons>
        {orderGuid && (
          <Button size="lg" fullWidth onClick={() => navigate(`/tracking/${orderGuid}`)}>
            🚴 Track Live Order ➔
          </Button>
        )}

        {orderGuid && (
          <Button variant="outline" size="md" fullWidth onClick={() => navigate(`/invoice/${orderGuid}`)}>
            🧾 View Tax Invoice
          </Button>
        )}

        <Button variant="ghost" size="sm" onClick={() => navigate('/restaurants')}>
          Browse more restaurants
        </Button>
      </ActionButtons>
    </SuccessContainer>
  );
};
