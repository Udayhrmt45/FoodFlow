import { useState, useEffect, type FC } from 'react';
import styled from 'styled-components';
import { useNavigate } from 'react-router-dom';
import { theme } from '../../styles/GlobalStyles';
import { OrderCard } from '../../components/order/OrderCard';
import { EmptyState } from '../../components/common/EmptyState';
import { orderApi } from '../../api/orderApi';
import { mapOrderResponseToOrder } from '../../utils/mappers';
import type { Order } from '../../types';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageHeader = styled.div`
  margin-bottom: 24px;
`;

const PageTitle = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 6px;
`;

const TabsRow = styled.div`
  display: flex;
  gap: 10px;
  border-bottom: 1px solid ${theme.colors.border};
  margin-bottom: 24px;
`;

const TabButton = styled.button<{ $active: boolean }>`
  padding: 10px 16px;
  font-size: 14px;
  font-weight: 700;
  color: ${(props) => (props.$active ? theme.colors.primary : theme.colors.textMuted)};
  border-bottom: 2px solid ${(props) => (props.$active ? theme.colors.primary : 'transparent')};
  transition: ${theme.transitions.default};

  &:hover {
    color: ${theme.colors.primary};
  }
`;

const OrdersList = styled.div`
  display: flex;
  flex-direction: column;
  gap: 20px;
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 40px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const OrdersPage: FC = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState<'ALL' | 'ACTIVE' | 'PAST'>('ALL');
  const [backendOrders, setBackendOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    let isMounted = true;
    const fetchOrders = async () => {
      setLoading(true);
      try {
        const res = await orderApi.getCustomerOrders();
        if (isMounted && res.success && res.data) {
          setBackendOrders(res.data.map(mapOrderResponseToOrder));
        }
      } catch (err) {
        console.error('Error fetching customer orders', err);
      } finally {
        if (isMounted) setLoading(false);
      }
    };

    fetchOrders();
    return () => {
      isMounted = false;
    };
  }, []);

  const orders = backendOrders;

  const filteredOrders = orders.filter((order) => {
    const isLive = ['PLACED', 'ACCEPTED', 'PREPARING', 'READY', 'OUT_FOR_DELIVERY'].includes(
      order.status
    );
    if (activeTab === 'ACTIVE') return isLive;
    if (activeTab === 'PAST') return !isLive;
    return true;
  });

  return (
    <PageContainer>
      <PageHeader>
        <PageTitle>My Food Orders</PageTitle>
      </PageHeader>

      <TabsRow>
        <TabButton $active={activeTab === 'ALL'} onClick={() => setActiveTab('ALL')}>
          All Orders ({orders.length})
        </TabButton>
        <TabButton $active={activeTab === 'ACTIVE'} onClick={() => setActiveTab('ACTIVE')}>
          Active Orders
        </TabButton>
        <TabButton $active={activeTab === 'PAST'} onClick={() => setActiveTab('PAST')}>
          Past Orders
        </TabButton>
      </TabsRow>

      {loading ? (
        <LoadingText>Loading your orders...</LoadingText>
      ) : filteredOrders.length === 0 ? (
        <EmptyState
          icon="🥡"
          title="No Orders Found"
          description="You haven't placed any orders in this category yet."
          actionText="Explore Restaurants"
          onAction={() => navigate('/restaurants')}
        />
      ) : (
        <OrdersList>
          {filteredOrders.map((order) => (
            <OrderCard key={order.orderGuid} order={order} />
          ))}
        </OrdersList>
      )}
    </PageContainer>
  );
};

