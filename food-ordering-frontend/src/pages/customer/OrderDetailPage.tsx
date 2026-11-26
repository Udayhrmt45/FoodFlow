import { useState, useEffect, type FC } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { OrderStatusBadge, VegNonVegBadge } from '../../components/common/Badge';
import { Button } from '../../components/common/Button';
import { EmptyState } from '../../components/common/EmptyState';
import { orderApi } from '../../api/orderApi';
import { mapOrderResponseToOrder } from '../../utils/mappers';
import type { Order } from '../../types';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const BackLink = styled(Link)`
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.textMuted};
  margin-bottom: 20px;

  &:hover {
    color: ${theme.colors.primary};
  }
`;

const DetailCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 28px;
  box-shadow: ${theme.shadows.sm};
  margin-bottom: 24px;
`;

const OrderHeader = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-wrap: wrap;
  gap: 16px;
  padding-bottom: 20px;
  border-bottom: 1px solid ${theme.colors.borderLight};
  margin-bottom: 20px;
`;

const OrderTitle = styled.h1`
  font-size: 22px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 4px;
`;

const OrderTime = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
`;

const SectionTitle = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 14px;
`;

const ItemRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid ${theme.colors.borderLight};
  font-size: 14px;

  &:last-child {
    border-bottom: none;
  }
`;

const ItemLeft = styled.div`
  display: flex;
  align-items: center;
  gap: 10px;
`;

const BillBreakdown = styled.div`
  background-color: ${theme.colors.borderLight};
  border-radius: ${theme.radii.md};
  padding: 16px;
  margin-top: 20px;
`;

const BillLine = styled.div<{ $bold?: boolean }>`
  display: flex;
  justify-content: space-between;
  font-size: ${(props) => (props.$bold ? '15px' : '13px')};
  font-weight: ${(props) => (props.$bold ? '800' : '500')};
  color: ${(props) => (props.$bold ? theme.colors.text : theme.colors.textMuted)};
  margin-bottom: 8px;

  &:last-child {
    margin-bottom: 0;
    padding-top: 8px;
    border-top: 1px dashed ${theme.colors.border};
  }
`;

const ActionRow = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 24px;
  flex-wrap: wrap;
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const OrderDetailPage: FC = () => {
  const { orderGuid } = useParams<{ orderGuid: string }>();
  const navigate = useNavigate();

  const [backendOrder, setBackendOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [cancelling, setCancelling] = useState<boolean>(false);
  const [errorMsg, setErrorMsg] = useState<string>('');

  useEffect(() => {
    let isMounted = true;
    const fetchOrder = async () => {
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
        console.error('Error fetching order by ID:', err?.response?.data || err?.message || err);

        // If 404, check if parameter was an orderNumber rather than orderGuid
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
            err?.response?.data?.message || 'Could not find details for this order.';
          setErrorMsg(apiMessage);
        }
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchOrder();
    return () => {
      isMounted = false;
    };
  }, [orderGuid]);

  const handleCancelOrder = async () => {
    const targetGuid = backendOrder?.orderGuid || orderGuid;
    if (!targetGuid) return;
    if (!window.confirm('Are you sure you want to cancel this order?')) return;
    setCancelling(true);
    try {
      const res = await orderApi.updateOrderStatus(targetGuid, 'CANCELLED');
      if (res.success && res.data) {
        setBackendOrder(mapOrderResponseToOrder(res.data));
      } else {
        alert(res.message || 'Failed to cancel order.');
      }
    } catch (err: any) {
      console.error('Failed to cancel order via API:', err);
      alert(err?.response?.data?.message || 'Failed to cancel order.');
    } finally {
      setCancelling(false);
    }
  };

  if (loading) {
    return (
      <PageContainer>
        <LoadingText>Loading order details...</LoadingText>
      </PageContainer>
    );
  }

  if (errorMsg || !backendOrder) {
    return (
      <PageContainer>
        <EmptyState
          icon="📦"
          title="Order Not Found"
          description={errorMsg || "We couldn't locate details for this order."}
          actionText="Back to Orders"
          onAction={() => navigate('/orders')}
        />
      </PageContainer>
    );
  }

  const order = backendOrder;

  const isLive = ['PLACED', 'ACCEPTED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY'].includes(
    order.status
  );

  return (
    <PageContainer>
      <BackLink to="/orders">← Back to all orders</BackLink>

      <DetailCard>
        <OrderHeader>
          <div>
            <OrderTitle>Order #{order.orderNumber || order.orderGuid}</OrderTitle>
            <OrderTime>
              Placed on {new Date(order.createdAt).toLocaleString()} • {order.restaurantName}
            </OrderTime>
          </div>

          <OrderStatusBadge status={order.status} />
        </OrderHeader>

        <SectionTitle>Ordered Items ({order.items.reduce((s, i) => s + i.quantity, 0)})</SectionTitle>
        <div>
          {order.items.map((item, idx) => (
            <ItemRow key={idx}>
              <ItemLeft>
                <VegNonVegBadge isVeg={item.isVeg} />
                <span>
                  <strong>{item.quantity} ×</strong> {item.name}
                </span>
              </ItemLeft>
              <span>₹{item.price * item.quantity}</span>
            </ItemRow>
          ))}
        </div>

        <BillBreakdown>
          <BillLine>
            <span>Item Total</span>
            <span>₹{order.itemTotal}</span>
          </BillLine>
          <BillLine>
            <span>GST & Taxes</span>
            <span>₹{order.taxAmount}</span>
          </BillLine>
          <BillLine $bold>
            <span>Total Paid ({order.paymentMethod})</span>
            <span>₹{order.grandTotal}</span>
          </BillLine>
        </BillBreakdown>

        <div style={{ marginTop: '24px' }}>
          <SectionTitle>Delivery Address</SectionTitle>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted, lineHeight: '1.6' }}>
            <strong>{order.userName}</strong> ({order.userPhone})<br />
            {order.deliveryAddress.street}, {order.deliveryAddress.landmark ? `${order.deliveryAddress.landmark}, ` : ''}
            {order.deliveryAddress.city} - {order.deliveryAddress.pincode}
          </p>
        </div>

        {order.orderNotes && (
          <div style={{ marginTop: '16px' }}>
            <SectionTitle>Cooking / Delivery Notes</SectionTitle>
            <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
              "{order.orderNotes}"
            </p>
          </div>
        )}

        <ActionRow>
          {isLive && (
            <Button size="md" onClick={() => navigate(`/tracking/${order.orderGuid}`)}>
              🚴 Track Live Progress
            </Button>
          )}

          <Button variant="outline" size="md" onClick={() => navigate(`/invoice/${order.orderGuid}`)}>
            🧾 View / Print Invoice
          </Button>

          {order.status === 'PLACED' && (
            <Button
              variant="danger"
              size="md"
              disabled={cancelling}
              onClick={handleCancelOrder}
            >
              {cancelling ? 'Cancelling Order...' : 'Cancel Order'}
            </Button>
          )}
        </ActionRow>
      </DetailCard>
    </PageContainer>
  );
};

