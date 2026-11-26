import { useState, useEffect, type FC } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { InvoiceView } from '../../components/order/InvoiceView';
import { EmptyState } from '../../components/common/EmptyState';
import { orderApi } from '../../api/orderApi';
import { invoiceApi } from '../../api/invoiceApi';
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

  @media print {
    display: none;
  }
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const InvoicePage: FC = () => {
  const { orderGuid } = useParams<{ orderGuid: string }>();
  const navigate = useNavigate();

  const [backendOrder, setBackendOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [errorMsg, setErrorMsg] = useState<string>('');

  useEffect(() => {
    let isMounted = true;
    const fetchOrderInvoice = async () => {
      if (!orderGuid) {
        if (isMounted) setLoading(false);
        return;
      }
      setLoading(true);
      setErrorMsg('');

      try {
        const invRes = await invoiceApi.getInvoiceByOrderGuid(orderGuid);
        if (isMounted && invRes.success && invRes.data) {
          if (invRes.data.order) {
            setBackendOrder(mapOrderResponseToOrder(invRes.data.order));
            return;
          }
        }
      } catch (invErr) {
        // Fallback to fetching order directly if invoice endpoint is pending or missing
      }

      try {
        const res = await orderApi.getOrderById(orderGuid);
        if (isMounted && res.success && res.data) {
          setBackendOrder(mapOrderResponseToOrder(res.data));
          return;
        }
      } catch (err: any) {
        console.error('Error fetching order for invoice:', err?.response?.data || err?.message || err);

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
            console.error('Error resolving invoice order by number:', listErr);
          }
        }

        if (isMounted) {
          setErrorMsg(err?.response?.data?.message || 'Could not locate invoice for this order.');
        }
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchOrderInvoice();
    return () => {
      isMounted = false;
    };
  }, [orderGuid]);

  if (loading) {
    return (
      <PageContainer>
        <LoadingText>Loading tax invoice...</LoadingText>
      </PageContainer>
    );
  }

  if (errorMsg || !backendOrder) {
    return (
      <PageContainer>
        <EmptyState
          icon="🧾"
          title="Invoice Not Found"
          description={errorMsg || 'Could not locate invoice for this order.'}
          actionText="Back to Orders"
          onAction={() => navigate('/orders')}
        />
      </PageContainer>
    );
  }

  const order = backendOrder;

  return (
    <PageContainer>
      <BackLink to={`/orders/${order.orderGuid}`}>← Back to Order</BackLink>
      <InvoiceView order={order} />
    </PageContainer>
  );
};

