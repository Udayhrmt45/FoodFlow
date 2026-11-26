import type { FC, ReactNode } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import type { OrderStatus, RestaurantStatus } from '../../types';

// Veg / Non-Veg Indicator Icon Component
const VegBox = styled.div<{ $isVeg: boolean }>`
  width: 16px;
  height: 16px;
  border: 1.5px solid ${(props) => (props.$isVeg ? theme.colors.veg : theme.colors.nonVeg)};
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  background-color: #ffffff;
  flex-shrink: 0;
`;

const VegDot = styled.div<{ $isVeg: boolean }>`
  width: 8px;
  height: 8px;
  border-radius: ${(props) => (props.$isVeg ? '50%' : '2px')};
  background-color: ${(props) => (props.$isVeg ? theme.colors.veg : theme.colors.nonVeg)};
`;

export const VegNonVegBadge: FC<{ isVeg: boolean }> = ({ isVeg }) => {
  return (
    <VegBox $isVeg={isVeg} title={isVeg ? 'Pure Veg' : 'Non-Veg'}>
      <VegDot $isVeg={isVeg} />
    </VegBox>
  );
};

// Generic Tag/Badge
const StyledBadge = styled.span<{ $bgColor?: string; $textColor?: string }>`
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  font-size: 12px;
  font-weight: 600;
  border-radius: ${theme.radii.full};
  background-color: ${(props) => props.$bgColor || theme.colors.borderLight};
  color: ${(props) => props.$textColor || theme.colors.text};
`;

// Order Status Badge Helper
export const OrderStatusBadge: FC<{ status: OrderStatus }> = ({ status }) => {
  let bgColor = theme.colors.borderLight;
  let textColor = theme.colors.text;
  let label = status.replace(/_/g, ' ');

  switch (status) {
    case 'PLACED':
      bgColor = '#E0F2FE';
      textColor = '#0284C7';
      break;
    case 'ACCEPTED':
      bgColor = '#EDE9FE';
      textColor = '#7C3AED';
      break;
    case 'PREPARING':
      bgColor = theme.colors.warningLight;
      textColor = '#D97706';
      break;
    case 'READY':
      bgColor = '#F3E8FF';
      textColor = '#9333EA';
      break;
    case 'OUT_FOR_DELIVERY':
      bgColor = theme.colors.primaryLight;
      textColor = theme.colors.primary;
      break;
    case 'DELIVERED':
      bgColor = theme.colors.successLight;
      textColor = theme.colors.veg;
      break;
    case 'REJECTED':
    case 'CANCELLED':
      bgColor = theme.colors.dangerLight;
      textColor = theme.colors.danger;
      break;
  }

  return (
    <StyledBadge $bgColor={bgColor} $textColor={textColor}>
      ● {label}
    </StyledBadge>
  );
};

// Restaurant Status Badge Helper
export const RestaurantStatusBadge: FC<{ status: RestaurantStatus }> = ({ status }) => {
  let bgColor = theme.colors.borderLight;
  let textColor = theme.colors.text;

  switch (status) {
    case 'APPROVED':
      bgColor = theme.colors.successLight;
      textColor = theme.colors.veg;
      break;
    case 'PENDING':
      bgColor = theme.colors.warningLight;
      textColor = '#D97706';
      break;
    case 'REJECTED':
    case 'SUSPENDED':
      bgColor = theme.colors.dangerLight;
      textColor = theme.colors.danger;
      break;
  }

  return (
    <StyledBadge $bgColor={bgColor} $textColor={textColor}>
      {status}
    </StyledBadge>
  );
};

export const Tag: FC<{
  children: ReactNode;
  variant?: 'primary' | 'success' | 'warning' | 'default';
}> = ({ children, variant = 'default' }) => {
  let bgColor = theme.colors.borderLight;
  let textColor = theme.colors.textMuted;

  if (variant === 'primary') {
    bgColor = theme.colors.primaryLight;
    textColor = theme.colors.primary;
  } else if (variant === 'success') {
    bgColor = theme.colors.successLight;
    textColor = theme.colors.veg;
  } else if (variant === 'warning') {
    bgColor = theme.colors.warningLight;
    textColor = '#B45309';
  }

  return <StyledBadge $bgColor={bgColor} $textColor={textColor}>{children}</StyledBadge>;
};
