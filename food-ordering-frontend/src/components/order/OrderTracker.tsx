import type { FC } from 'react';
import styled from 'styled-components';
import type { Order, OrderStatus } from '../../types';
import { theme } from '../../styles/GlobalStyles';

interface OrderTrackerProps {
  order: Order;
}

const TrackerContainer = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 24px;
  box-shadow: ${theme.shadows.sm};
`;

const StepsTimeline = styled.div`
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  position: relative;
  margin: 32px 0;

  &::before {
    content: '';
    position: absolute;
    top: 20px;
    left: 40px;
    right: 40px;
    height: 4px;
    background-color: ${theme.colors.border};
    z-index: 1;
  }

  @media (max-width: 650px) {
    flex-direction: column;
    gap: 24px;
    padding-left: 20px;

    &::before {
      top: 20px;
      bottom: 20px;
      left: 36px;
      right: auto;
      width: 4px;
      height: auto;
    }
  }
`;

const StepItem = styled.div<{ $active: boolean; $completed: boolean }>`
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
  text-align: center;
  flex: 1;

  @media (max-width: 650px) {
    flex-direction: row;
    gap: 16px;
    text-align: left;
  }
`;

const StepIconCircle = styled.div<{ $active: boolean; $completed: boolean }>`
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: ${(props) =>
    props.$completed
      ? theme.colors.veg
      : props.$active
      ? theme.colors.primary
      : '#ffffff'};
  border: 3px solid
    ${(props) =>
      props.$completed
        ? theme.colors.veg
        : props.$active
        ? theme.colors.primary
        : theme.colors.border};
  color: ${(props) => (props.$completed || props.$active ? '#ffffff' : theme.colors.textMuted)};
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 8px;
  box-shadow: ${(props) => (props.$active ? `0 0 0 4px ${theme.colors.primaryLight}` : 'none')};
  transition: ${theme.transitions.default};

  @media (max-width: 650px) {
    margin-bottom: 0;
  }
`;

const StepLabel = styled.div<{ $active: boolean; $completed: boolean }>`
  font-size: 13px;
  font-weight: ${(props) => (props.$active || props.$completed ? '700' : '500')};
  color: ${(props) =>
    props.$active ? theme.colors.primary : props.$completed ? theme.colors.text : theme.colors.textMuted};
`;

const stages: { status: OrderStatus; label: string; icon: string }[] = [
  { status: 'PLACED', label: 'Order Placed', icon: '📝' },
  { status: 'ACCEPTED', label: 'Accepted by Restaurant', icon: '✅' },
  { status: 'PREPARING', label: 'Preparing Food', icon: '👨‍🍳' },
  { status: 'READY', label: 'Food Ready', icon: '📦' },
  { status: 'OUT_FOR_DELIVERY', label: 'Out for Delivery', icon: '🚴' },
  { status: 'DELIVERED', label: 'Delivered', icon: '🎉' },
];

export const OrderTracker: FC<OrderTrackerProps> = ({ order }) => {
  if (order.status === 'CANCELLED' || order.status === 'REJECTED') {
    const isCancelled = order.status === 'CANCELLED';
    return (
      <TrackerContainer>
        <div
          style={{
            padding: '24px',
            borderRadius: theme.radii.md,
            backgroundColor: theme.colors.dangerLight,
            color: theme.colors.danger,
            border: `1px solid ${theme.colors.danger}`,
            textAlign: 'center',
          }}
        >
          <div style={{ fontSize: '36px', marginBottom: '8px' }}>
            {isCancelled ? '🚫' : '❌'}
          </div>
          <h3 style={{ fontSize: '18px', fontWeight: 800, marginBottom: '6px' }}>
            Order {isCancelled ? 'Cancelled' : 'Rejected'}
          </h3>
          <p style={{ fontSize: '13px', margin: 0 }}>
            {isCancelled
              ? 'This order was cancelled and will not be fulfilled.'
              : 'The restaurant was unable to accept this order.'}
          </p>
        </div>
      </TrackerContainer>
    );
  }

  const currentStatusIndex = stages.findIndex((s) => s.status === order.status);

  return (
    <TrackerContainer>
      <StepsTimeline>
        {stages.map((stage, idx) => {
          const isCompleted = currentStatusIndex > idx || order.status === 'DELIVERED';
          const isActive = currentStatusIndex === idx && order.status !== 'DELIVERED';

          return (
            <StepItem key={stage.status} $active={isActive} $completed={isCompleted}>
              <StepIconCircle $active={isActive} $completed={isCompleted}>
                {isCompleted ? '✓' : stage.icon}
              </StepIconCircle>
              <StepLabel $active={isActive} $completed={isCompleted}>
                {stage.label}
              </StepLabel>
            </StepItem>
          );
        })}
      </StepsTimeline>
    </TrackerContainer>
  );
};
