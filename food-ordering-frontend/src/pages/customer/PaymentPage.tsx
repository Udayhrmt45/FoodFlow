import { useState, type FC } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { paymentApi } from '../../api/paymentApi';

const Container = styled.div`
  max-width: 500px;
  margin: 40px auto;
  padding: 32px 24px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.border};
  box-shadow: ${theme.shadows.lg};
  text-align: center;
`;

const GatewayTitle = styled.h2`
  font-size: 20px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 8px;
`;

const GatewaySubtitle = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  margin-bottom: 24px;
`;

const AmountBox = styled.div`
  background: ${theme.colors.primaryLight};
  border: 1px dashed ${theme.colors.primary};
  border-radius: ${theme.radii.md};
  padding: 16px;
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.primary};
  margin-bottom: 24px;
`;

const QrCodeBox = styled.div`
  width: 160px;
  height: 160px;
  margin: 0 auto 20px;
  background-color: ${theme.colors.borderLight};
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: ${theme.radii.md};
  font-size: 48px;
  border: 2px dashed ${theme.colors.border};
`;

export const PaymentPage: FC = () => {
  const { cart, clearCart } = useApp();
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const [isProcessing, setIsProcessing] = useState(false);

  const orderGuid = searchParams.get('orderGuid') || '';
  const method = searchParams.get('method') || 'UPI';
  const amount = searchParams.get('amount') || cart.grandTotal || 0;

  const [errorMsg, setErrorMsg] = useState('');

  const handleSimulateSuccess = async () => {
    if (!orderGuid) {
      setErrorMsg('No valid order found. Please checkout from your cart.');
      return;
    }

    setIsProcessing(true);
    setErrorMsg('');
    try {
      const res = await paymentApi.processPayment({
        orderGuid,
        paymentMethod: method as any,
      });
      if (res.success) {
        clearCart();
        navigate(`/payment/success?orderGuid=${orderGuid}`);
      } else {
        setErrorMsg(res.message || 'Payment failed on backend.');
        navigate('/payment/failed');
      }
    } catch (err: any) {
      console.error('Payment API call failed', err);
      const apiMessage = err?.response?.data?.message || err?.message || 'Payment transaction failed.';
      setErrorMsg(`Payment error: ${apiMessage}`);
      navigate('/payment/failed');
    } finally {
      setIsProcessing(false);
    }
  };

  return (
    <Container>
      <GatewayTitle>🔒 Secure Payment Gateway</GatewayTitle>
      <GatewaySubtitle>Simulating payment transaction</GatewaySubtitle>

      <AmountBox>₹{amount}</AmountBox>

      <QrCodeBox>📱</QrCodeBox>

      <div style={{ fontSize: '13px', color: theme.colors.textMuted, marginBottom: '24px' }}>
        Scan with any UPI App or tap below to test flow
      </div>

      {errorMsg && (
        <div style={{ color: theme.colors.danger, marginBottom: '16px', fontWeight: 600, fontSize: '13px' }}>
          ⚠️ {errorMsg}
        </div>
      )}

      <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
        <Button size="lg" fullWidth disabled={isProcessing} onClick={handleSimulateSuccess}>
          {isProcessing ? 'Verifying Transaction...' : 'Simulate Successful Payment (Demo)'}
        </Button>

      </div>
    </Container>
  );
};

