import type { FC } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';

const PageContainer = styled.div`
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageHeader = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
`;

const Title = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const StatsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
`;

const StatCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 22px;
  box-shadow: ${theme.shadows.sm};
  display: flex;
  flex-direction: column;
  gap: 6px;
`;

const StatLabel = styled.div`
  font-size: 13px;
  font-weight: 600;
  color: ${theme.colors.textMuted};
`;

const StatNumber = styled.div`
  font-size: 28px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const StatTrend = styled.div`
  font-size: 12px;
  font-weight: 700;
  color: ${theme.colors.veg};
`;

const ContentGrid = styled.div`
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;

  @media (max-width: 850px) {
    grid-template-columns: 1fr;
  }
`;

const SectionCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 24px;
  box-shadow: ${theme.shadows.sm};
`;

const SectionHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
`;

const SectionTitle = styled.h3`
  font-size: 18px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const Table = styled.table`
  width: 100%;
  border-collapse: collapse;
`;

const Th = styled.th`
  text-align: left;
  padding: 10px 12px;
  font-size: 12px;
  font-weight: 700;
  color: ${theme.colors.textMuted};
  border-bottom: 1px solid ${theme.colors.borderLight};
  text-transform: uppercase;
`;

const Td = styled.td`
  padding: 12px;
  font-size: 13px;
  color: ${theme.colors.text};
  border-bottom: 1px solid ${theme.colors.borderLight};
`;

export const AdminDashboardPage: FC = () => {
  const { restaurants, orders, foodItems } = useApp();
  const navigate = useNavigate();

  const totalGrossMerchandiseValue = orders.reduce((sum, o) => sum + o.grandTotal, 0);
  const platformCommission = totalGrossMerchandiseValue * 0.15; // 15% platform fee

  const pendingRestaurants = restaurants.filter((r) => r.status === 'PENDING').length;
  const approvedRestaurants = restaurants.filter((r) => r.status === 'APPROVED').length;

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Platform Administration</Title>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
            System overview, business analytics, and merchant health
          </p>
        </div>

        <Button size="md" onClick={() => navigate('/admin/restaurants')}>
          Manage Restaurants ➔
        </Button>
      </PageHeader>

      <StatsGrid>
        <StatCard>
          <StatLabel>Gross Merchandise Value (GMV)</StatLabel>
          <StatNumber style={{ color: theme.colors.primary }}>₹{totalGrossMerchandiseValue.toFixed(0)}</StatNumber>
          <StatTrend>↑ +18.4% this month</StatTrend>
        </StatCard>

        <StatCard>
          <StatLabel>Platform Revenue (Commission)</StatLabel>
          <StatNumber style={{ color: theme.colors.veg }}>₹{platformCommission.toFixed(0)}</StatNumber>
          <StatTrend>↑ 15% Take-rate</StatTrend>
        </StatCard>

        <StatCard>
          <StatLabel>Active Restaurants</StatLabel>
          <StatNumber>{approvedRestaurants}</StatNumber>
          <div style={{ fontSize: '12px', color: pendingRestaurants > 0 ? '#d97706' : '#64748b' }}>
            {pendingRestaurants} pending approval
          </div>
        </StatCard>

        <StatCard>
          <StatLabel>Total Food Items</StatLabel>
          <StatNumber>{foodItems.length}</StatNumber>
          <div style={{ fontSize: '12px', color: '#64748b' }}>Across all menus</div>
        </StatCard>
      </StatsGrid>

      <ContentGrid>
        {/* Recent Orders Overview */}
        <SectionCard>
          <SectionHeader>
            <SectionTitle>Recent Platform Orders</SectionTitle>
          </SectionHeader>

          <Table>
            <thead>
              <tr>
                <Th>Order ID</Th>
                <Th>Customer</Th>
                <Th>Restaurant</Th>
                <Th>Total</Th>
                <Th>Status</Th>
              </tr>
            </thead>
            <tbody>
              {orders.slice(0, 5).map((o) => (
                <tr key={o.orderGuid}>
                  <Td style={{ fontWeight: 700 }}>{o.orderGuid}</Td>
                  <Td>{o.userName}</Td>
                  <Td>{o.restaurantName}</Td>
                  <Td style={{ fontWeight: 700 }}>₹{o.grandTotal}</Td>
                  <Td>{o.status}</Td>
                </tr>
              ))}
            </tbody>
          </Table>
        </SectionCard>

        {/* Quick Admin Actions & Status */}
        <SectionCard>
          <SectionHeader>
            <SectionTitle>Pending Approvals</SectionTitle>
          </SectionHeader>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
            {restaurants.filter((r) => r.status === 'PENDING').length === 0 ? (
              <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
                No pending restaurant applications.
              </p>
            ) : (
              restaurants
                .filter((r) => r.status === 'PENDING')
                .map((rest) => (
                  <div
                    key={rest.restaurantGuid}
                    style={{
                      background: theme.colors.borderLight,
                      padding: '12px',
                      borderRadius: '8px',
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                    }}
                  >
                    <div>
                      <div style={{ fontWeight: 700, fontSize: '14px' }}>{rest.name}</div>
                      <div style={{ fontSize: '12px', color: theme.colors.textMuted }}>{rest.city}</div>
                    </div>
                    <Button
                      size="sm"
                      onClick={() => navigate('/admin/restaurants')}
                    >
                      Review
                    </Button>
                  </div>
                ))
            )}

            <Button
              variant="outline"
              size="md"
              fullWidth
              style={{ marginTop: '12px' }}
              onClick={() => navigate('/admin/restaurants')}
            >
              Go to Restaurant Directory ➔
            </Button>
          </div>
        </SectionCard>
      </ContentGrid>
    </PageContainer>
  );
};
