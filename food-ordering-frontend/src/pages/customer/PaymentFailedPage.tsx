import type { FC } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';

const FailedContainer = styled.div`
  max-width: 540px;
  margin: 50px auto;
  padding: 40px 32px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.lg};
  text-align: center;
`;

const ErrorIcon = styled.div`
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  font-size: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  border: 2px solid ${theme.colors.danger};
`;

const Title = styled.h1`
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 8px;
`;

const Description = styled.p`
  font-size: 14px;
  color: ${theme.colors.textMuted};
  margin-bottom: 28px;
  line-height: 1.5;
`;

const ActionGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 12px;
`;

export const PaymentFailedPage: FC = () => {
  const navigate = useNavigate();

  return (
    <FailedContainer>
      <ErrorIcon>✕</ErrorIcon>
      <Title>Payment Failed or Cancelled</Title>
      <Description>
        We were unable to process your payment. If any amount was deducted from your account, it will be automatically refunded within 2-3 business days.
      </Description>

      <ActionGroup>
        <Button size="lg" fullWidth onClick={() => navigate('/checkout')}>
          Try Payment Again ➔
        </Button>

        <Button variant="ghost" size="md" onClick={() => navigate('/cart')}>
          Return to Cart
        </Button>
      </ActionGroup>
    </FailedContainer>
  );
};
