import type { FC } from 'react';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';

interface BillSummaryProps {
  showCouponInput?: boolean;
}

const SummaryCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
`;

const SectionTitle = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
`;

const BillRow = styled.div<{ $isBold?: boolean }>`
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: ${(props) => (props.$isBold ? '16px' : '14px')};
  font-weight: ${(props) => (props.$isBold ? '800' : '500')};
  color: ${(props) => (props.$isBold ? theme.colors.text : theme.colors.textMuted)};
  margin-bottom: 10px;
`;

const Divider = styled.hr`
  border: none;
  border-top: 1px dashed ${theme.colors.border};
  margin: 14px 0;
`;

export const BillSummary: FC<BillSummaryProps> = () => {
  const { cart } = useApp();

  return (
    <SummaryCard>
      <SectionTitle>🧾 Bill Details</SectionTitle>

      <BillRow>
        <span>Item Total</span>
        <span>₹{cart.itemTotal}</span>
      </BillRow>

      <BillRow>
        <span>GST & Restaurant Taxes</span>
        <span>₹{cart.taxAmount}</span>
      </BillRow>

      <Divider />

      <BillRow $isBold>
        <span>TO PAY</span>
        <span>₹{cart.grandTotal}</span>
      </BillRow>
    </SummaryCard>
  );
};
