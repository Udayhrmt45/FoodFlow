import { useState, useEffect, type FC } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { OrderTracker } from '../../components/order/OrderTracker';
import { EmptyState } from '../../components/common/EmptyState';
import { Button } from '../../components/common/Button';
import { orderApi } from '../../api/orderApi';
import { mapOrderResponseToOrder } from '../../utils/mappers';
import type { Order } from '../../types';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
  display: flex;
  flex-direction: column;
  gap: 24px;
`;

const BackLink = styled(Link)`
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.textMuted};

  &:hover {
    color: ${theme.colors.primary};
  }
`;

const HeaderBox = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
`;

const PageTitle = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const OrderSummaryCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const OrderTrackingPage: FC = () => {
  const { orderGuid } = useParams<{ orderGuid: string }>();
  const navigate = useNavigate();

  const [backendOrder, setBackendOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [errorMsg, setErrorMsg] = useState<string>('');

  useEffect(() => {
    let isMounted = true;
    const fetchOrderTracking = async () => {
      if (!orderGuid) {
        if (isMounted) setLoading(false);
        return;
      }
      setLoading(true);
      setErrorMsg('');

      try {
        const res = await orderApi.getOrderById(orderGuid);
        if (isMounted && res.success && res.data) {
          setBackendOrder(mapOrderResponseToOrder(res.data));
          return;
        }
      } catch (err: any) {
        console.error('Error fetching order by GUID:', err?.response?.data || err?.message || err);

        // If 404 Not Found, check if parameter was an orderNumber rather than an orderGuid
        if (err?.response?.status === 404) {
          try {
            const listRes = await orderApi.getCustomerOrders();
            if (isMounted && listRes.success && listRes.data) {
              const matched = listRes.data.find(
                (o) => o.orderNumber === orderGuid || o.orderGuid === orderGuid
              );
              if (matched) {
                const detailRes = await orderApi.getOrderById(matched.orderGuid);
                if (isMounted && detailRes.success && detailRes.data) {
                  setBackendOrder(mapOrderResponseToOrder(detailRes.data));
                  return;
                }
              }
            }
          } catch (listErr) {
            console.error('Error resolving order by number:', listErr);
          }
        }

        if (isMounted) {
          const apiMessage =
            err?.response?.data?.message ||
            'Could not find order. Please verify your order ID.';
          setErrorMsg(apiMessage);
        }
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchOrderTracking();
    return () => {
      isMounted = false;
    };
  }, [orderGuid]);

  if (loading) {
    return (
      <PageContainer>
        <LoadingText>Loading order tracking status...</LoadingText>
      </PageContainer>
    );
  }

  if (errorMsg || !backendOrder) {
    return (
      <PageContainer>
        <EmptyState
          icon="📦"
          title="Order Not Found"
          description={errorMsg || 'Could not find order to track.'}
          actionText="Back to Orders"
          onAction={() => navigate('/orders')}
        />
      </PageContainer>
    );
  }

  const order = backendOrder;

  return (
    <PageContainer>
      <BackLink to="/orders">← Back to Orders</BackLink>

      <HeaderBox>
        <div>
          <PageTitle>Tracking Order #{order.orderNumber || order.orderGuid}</PageTitle>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
            From <strong>{order.restaurantName}</strong> to {order.deliveryAddress.street}
          </p>
        </div>
      </HeaderBox>

      {/* Interactive Status Timeline */}
      <OrderTracker order={order} />

      {/* Order mini summary */}
      <OrderSummaryCard>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 700 }}>Order Summary</h3>
          <Button variant="outline" size="sm" onClick={() => navigate(`/orders/${order.orderGuid}`)}>
            View Full Breakdown
          </Button>
        </div>

        <div style={{ fontSize: '13px', color: theme.colors.textMuted, lineHeight: '1.6' }}>
          {order.items.map((i) => `${i.quantity}x ${i.name}`).join(' • ')}
        </div>
      </OrderSummaryCard>
    </PageContainer>
  );
};

