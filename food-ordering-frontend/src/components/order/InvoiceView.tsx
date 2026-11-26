import type { FC } from 'react';
import styled from 'styled-components';
import type { Order } from '../../types';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../common/Button';

interface InvoiceViewProps {
  order: Order;
}

const InvoiceContainer = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.border};
  padding: 36px;
  max-width: 800px;
  margin: 0 auto;
  box-shadow: ${theme.shadows.md};

  @media print {
    border: none;
    box-shadow: none;
    padding: 0;
  }
`;

const InvoiceHeader = styled.div`
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  border-bottom: 2px solid ${theme.colors.border};
  padding-bottom: 24px;
  margin-bottom: 24px;
`;

const BrandTitle = styled.div`
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.primary};
  margin-bottom: 4px;
`;

const TaxInvoiceLabel = styled.div`
  font-size: 20px;
  font-weight: 800;
  color: ${theme.colors.text};
  text-align: right;
`;

const InvoiceNumber = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  text-align: right;
`;

const DetailsGrid = styled.div`
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
  margin-bottom: 28px;
`;

const SectionHeader = styled.h4`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 8px;
`;

const TextLine = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  line-height: 1.5;
`;

const Table = styled.table`
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 24px;
`;

const Th = styled.th`
  background-color: ${theme.colors.borderLight};
  text-align: left;
  padding: 10px 12px;
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.text};
  border-bottom: 1px solid ${theme.colors.border};

  &:last-child {
    text-align: right;
  }
`;

const Td = styled.td`
  padding: 12px;
  font-size: 13px;
  color: ${theme.colors.text};
  border-bottom: 1px solid ${theme.colors.borderLight};

  &:last-child {
    text-align: right;
    font-weight: 600;
  }
`;

const BillCalculation = styled.div`
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 8px;
  margin-top: 16px;
  border-top: 2px solid ${theme.colors.border};
  padding-top: 16px;
`;

const CalcRow = styled.div<{ $isTotal?: boolean }>`
  display: flex;
  justify-content: space-between;
  width: 280px;
  font-size: ${(props) => (props.$isTotal ? '16px' : '13px')};
  font-weight: ${(props) => (props.$isTotal ? '800' : '500')};
  color: ${(props) => (props.$isTotal ? theme.colors.text : theme.colors.textMuted)};
`;

const ActionsRow = styled.div`
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 32px;

  @media print {
    display: none;
  }
`;

export const InvoiceView: FC<InvoiceViewProps> = ({ order }) => {
  const handlePrint = () => {
    window.print();
  };

  return (
    <InvoiceContainer>
      <InvoiceHeader>
        <div>
          <BrandTitle>🍔 FoodFlow</BrandTitle>
          <TextLine>Tax Invoice / Bill of Supply</TextLine>
        </div>
        <div>
          <TaxInvoiceLabel>TAX INVOICE</TaxInvoiceLabel>
          <InvoiceNumber>Order ID: {order.orderGuid}</InvoiceNumber>
          <InvoiceNumber>
            Date: {new Date(order.createdAt).toLocaleDateString()}
          </InvoiceNumber>
        </div>
      </InvoiceHeader>

      <DetailsGrid>
        <div>
          <SectionHeader>Sold By (Restaurant)</SectionHeader>
          <TextLine><strong>{order.restaurantName}</strong></TextLine>
          <TextLine>{order.restaurantAddress}</TextLine>
          <TextLine>GSTIN: 29ABCDE1234F1Z5</TextLine>
          <TextLine>FSSAI Lic: 11223344556677</TextLine>
        </div>

        <div>
          <SectionHeader>Billed To (Customer)</SectionHeader>
          <TextLine><strong>{order.userName}</strong></TextLine>
          <TextLine>{order.deliveryAddress.street}</TextLine>
          <TextLine>{order.deliveryAddress.city} - {order.deliveryAddress.pincode}</TextLine>
          <TextLine>Phone: {order.userPhone}</TextLine>
        </div>
      </DetailsGrid>

      <Table>
        <thead>
          <tr>
            <Th>Item Description</Th>
            <Th style={{ width: '80px', textAlign: 'center' }}>Qty</Th>
            <Th style={{ width: '100px', textAlign: 'right' }}>Unit Price</Th>
            <Th style={{ width: '100px' }}>Total</Th>
          </tr>
        </thead>
        <tbody>
          {order.items.map((item, idx) => (
            <tr key={idx}>
              <Td>
                {item.isVeg ? '🌱 ' : '🍗 '}
                {item.name}
              </Td>
              <Td style={{ textAlign: 'center' }}>{item.quantity}</Td>
              <Td style={{ textAlign: 'right' }}>₹{item.price}</Td>
              <Td>₹{item.price * item.quantity}</Td>
            </tr>
          ))}
        </tbody>
      </Table>

      <BillCalculation>
        <CalcRow>
          <span>Item Subtotal:</span>
          <span>₹{order.itemTotal}</span>
        </CalcRow>
        <CalcRow>
          <span>GST & Restaurant Taxes:</span>
          <span>₹{order.taxAmount}</span>
        </CalcRow>
        <CalcRow $isTotal>
          <span>Grand Total:</span>
          <span>₹{order.grandTotal}</span>
        </CalcRow>
        <CalcRow>
          <span>Payment Mode:</span>
          <span>{order.paymentMethod} ({order.paymentStatus})</span>
        </CalcRow>
      </BillCalculation>

      <ActionsRow>
        <Button variant="secondary" onClick={handlePrint}>
          🖨️ Print / Download PDF
        </Button>
      </ActionsRow>
    </InvoiceContainer>
  );
};
