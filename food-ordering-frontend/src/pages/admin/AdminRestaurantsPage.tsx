import { useEffect, useState, type FC } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { RestaurantStatusBadge } from '../../components/common/Badge';
import { Button } from '../../components/common/Button';
import { Modal } from '../../components/common/Modal';
import { adminApi } from '../../api/adminApi';
import type { RestaurantResponse } from '../../types/api';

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

const ControlsBar = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  background-color: #ffffff;
  padding: 14px 20px;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  margin-bottom: 24px;
`;

const SearchInput = styled.input`
  padding: 10px 16px;
  border-radius: ${theme.radii.full};
  border: 1px solid ${theme.colors.border};
  width: 280px;
  font-size: 13px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const StatusSelect = styled.select`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;
`;

const TableCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.sm};
  overflow-x: auto;
`;

const Table = styled.table`
  width: 100%;
  border-collapse: collapse;
  min-width: 750px;
`;

const Th = styled.th`
  text-align: left;
  padding: 14px 16px;
  font-size: 12px;
  font-weight: 700;
  color: ${theme.colors.textMuted};
  border-bottom: 1px solid ${theme.colors.border};
  background-color: ${theme.colors.borderLight};
  text-transform: uppercase;
`;

const Td = styled.td`
  padding: 14px 16px;
  font-size: 13px;
  color: ${theme.colors.text};
  border-bottom: 1px solid ${theme.colors.borderLight};
  vertical-align: middle;
`;

const RestImg = styled.img`
  width: 44px;
  height: 44px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
`;

export const AdminRestaurantsPage: FC = () => {
  const [restaurants, setRestaurants] = useState<RestaurantResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [searchQuery, setSearchQuery] = useState('');
  const [filterStatus, setFilterStatus] = useState<string>('ALL');
  const [selectedRestGuid, setSelectedRestGuid] = useState<string | null>(null);
  const [actionLoading, setActionLoading] = useState<string | null>(null);

  const fetchRestaurants = async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await adminApi.getAdminRestaurants();
      setRestaurants(res.data || []);
    } catch (err: any) {
      console.error('Failed to fetch admin restaurants:', err);
      setError('Failed to load restaurant directory.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRestaurants();
  }, []);

  const handleApprove = async (guid: string) => {
    try {
      setActionLoading(guid);
      const res = await adminApi.approveRestaurant(guid);
      if (res.data) {
        setRestaurants((prev) =>
          prev.map((r) => (r.restaurantGuid === guid ? res.data : r))
        );
      }
    } catch (err: any) {
      console.error('Approve failed:', err);
      alert('Failed to approve restaurant.');
    } finally {
      setActionLoading(null);
    }
  };

  const handleActivate = async (guid: string) => {
    try {
      setActionLoading(guid);
      const res = await adminApi.activateRestaurant(guid);
      if (res.data) {
        setRestaurants((prev) =>
          prev.map((r) => (r.restaurantGuid === guid ? res.data : r))
        );
      }
    } catch (err: any) {
      console.error('Activate failed:', err);
      alert('Failed to activate restaurant.');
    } finally {
      setActionLoading(null);
    }
  };

  const handleDeactivate = async (guid: string) => {
    try {
      setActionLoading(guid);
      const res = await adminApi.deactivateRestaurant(guid);
      if (res.data) {
        setRestaurants((prev) =>
          prev.map((r) => (r.restaurantGuid === guid ? res.data : r))
        );
      }
    } catch (err: any) {
      console.error('Deactivate failed:', err);
      alert('Failed to deactivate restaurant.');
    } finally {
      setActionLoading(null);
    }
  };

  const filteredRestaurants = restaurants.filter((r) => {
    if (filterStatus !== 'ALL') {
      if (filterStatus === 'PENDING' && r.approvalStatus !== 'PENDING') return false;
      if (filterStatus === 'APPROVED' && r.approvalStatus !== 'APPROVED') return false;
      if (filterStatus === 'REJECTED' && r.approvalStatus !== 'REJECTED') return false;
      if (filterStatus === 'ACTIVE' && (!r.isActive || r.approvalStatus !== 'APPROVED')) return false;
      if (filterStatus === 'INACTIVE' && r.isActive) return false;
    }
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      return (
        r.name.toLowerCase().includes(q) ||
        (r.city && r.city.toLowerCase().includes(q))
      );
    }
    return true;
  });

  const selectedRest = restaurants.find((r) => r.restaurantGuid === selectedRestGuid);

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Restaurant Merchant Oversight</Title>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
            Review merchant applications, approve listings, and manage store availability
          </p>
        </div>
      </PageHeader>

      {error && (
        <div
          style={{
            padding: '12px 16px',
            backgroundColor: '#fee2e2',
            color: '#dc2626',
            borderRadius: theme.radii.md,
            marginBottom: '20px',
            fontSize: '14px',
          }}
        >
          {error}
        </div>
      )}

      <ControlsBar>
        <SearchInput
          placeholder="Search restaurant by name or city..."
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />

        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <span style={{ fontSize: '13px', fontWeight: 600 }}>Filter:</span>
          <StatusSelect
            value={filterStatus}
            onChange={(e) => setFilterStatus(e.target.value)}
          >
            <option value="ALL">All Restaurants</option>
            <option value="APPROVED">Approved Only</option>
            <option value="PENDING">Pending Approval</option>
            <option value="ACTIVE">Active Stores</option>
            <option value="INACTIVE">Inactive Stores</option>
          </StatusSelect>
        </div>
      </ControlsBar>

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px', color: theme.colors.textMuted }}>
          Loading restaurant directory...
        </div>
      ) : (
        <TableCard>
          <Table>
            <thead>
              <tr>
                <Th>Restaurant</Th>
                <Th>Location</Th>
                <Th>Approval Status</Th>
                <Th>Active State</Th>
                <Th style={{ textAlign: 'right' }}>Actions</Th>
              </tr>
            </thead>
            <tbody>
              {filteredRestaurants.length === 0 ? (
                <tr>
                  <Td colSpan={5} style={{ textAlign: 'center', padding: '32px' }}>
                    No restaurants match the selected criteria.
                  </Td>
                </tr>
              ) : (
                filteredRestaurants.map((rest) => (
                  <tr key={rest.restaurantGuid}>
                    <Td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                        <RestImg
                          src={
                            rest.imageUrl ||
                            'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500&auto=format&fit=crop&q=80'
                          }
                          alt={rest.name}
                        />
                        <div>
                          <div style={{ fontWeight: 700 }}>{rest.name}</div>
                          <div style={{ fontSize: '12px', color: theme.colors.textMuted }}>
                            {rest.description || 'Restaurant'}
                          </div>
                        </div>
                      </div>
                    </Td>
                    <Td>
                      <div>{rest.city}</div>
                      <div
                        style={{
                          fontSize: '11px',
                          color: theme.colors.textMuted,
                          maxWidth: '180px',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          whiteSpace: 'nowrap',
                        }}
                      >
                        {rest.addressLine1} {rest.addressLine2}
                      </div>
                    </Td>
                    <Td>
                      <RestaurantStatusBadge status={rest.approvalStatus} />
                    </Td>
                    <Td>
                      <span
                        style={{
                          fontSize: '12px',
                          fontWeight: 700,
                          padding: '4px 10px',
                          borderRadius: '12px',
                          backgroundColor: rest.isActive ? '#dcfce7' : '#f1f5f9',
                          color: rest.isActive ? '#166534' : '#64748b',
                        }}
                      >
                        {rest.isActive ? 'Active' : 'Inactive'}
                      </span>
                    </Td>
                    <Td style={{ textAlign: 'right' }}>
                      <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '6px' }}>
                        {rest.approvalStatus === 'PENDING' && (
                          <Button
                            size="sm"
                            disabled={actionLoading === rest.restaurantGuid}
                            onClick={() => handleApprove(rest.restaurantGuid)}
                          >
                            Approve
                          </Button>
                        )}

                        {rest.approvalStatus === 'APPROVED' && rest.isActive && (
                          <Button
                            variant="danger"
                            size="sm"
                            disabled={actionLoading === rest.restaurantGuid}
                            onClick={() => handleDeactivate(rest.restaurantGuid)}
                          >
                            Deactivate
                          </Button>
                        )}

                        {rest.approvalStatus === 'APPROVED' && !rest.isActive && (
                          <Button
                            variant="secondary"
                            size="sm"
                            disabled={actionLoading === rest.restaurantGuid}
                            onClick={() => handleActivate(rest.restaurantGuid)}
                          >
                            Activate
                          </Button>
                        )}

                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => setSelectedRestGuid(rest.restaurantGuid)}
                        >
                          Inspect
                        </Button>
                      </div>
                    </Td>
                  </tr>
                ))
              )}
            </tbody>
          </Table>
        </TableCard>
      )}

      {/* Inspect Modal */}
      <Modal
        isOpen={!!selectedRestGuid}
        onClose={() => setSelectedRestGuid(null)}
        title={selectedRest?.name || 'Restaurant Details'}
      >
        {selectedRest && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '14px', fontSize: '14px' }}>
            <img
              src={
                selectedRest.imageUrl ||
                'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=500&auto=format&fit=crop&q=80'
              }
              alt={selectedRest.name}
              style={{ width: '100%', height: '160px', objectFit: 'cover', borderRadius: '8px' }}
            />
            <div>
              <strong>Description:</strong> {selectedRest.description || 'N/A'}
            </div>
            <div>
              <strong>Address:</strong> {selectedRest.addressLine1} {selectedRest.addressLine2}, {selectedRest.city}, {selectedRest.state} - {selectedRest.pinCode}
            </div>
            <div>
              <strong>Contact Email:</strong> {selectedRest.email || 'N/A'}
            </div>
            <div>
              <strong>Contact Phone:</strong> {selectedRest.phone || 'N/A'}
            </div>
            <div>
              <strong>Hours:</strong> {selectedRest.openingTime || '09:00'} - {selectedRest.closingTime || '22:00'}
            </div>
            <div>
              <strong>Approval Status:</strong> <RestaurantStatusBadge status={selectedRest.approvalStatus} />
            </div>
            <div>
              <strong>Store Status:</strong> {selectedRest.isActive ? 'Active' : 'Inactive'}
            </div>

            <div style={{ display: 'flex', gap: '10px', marginTop: '16px', justifyContent: 'flex-end' }}>
              {selectedRest.approvalStatus === 'PENDING' && (
                <Button
                  size="md"
                  onClick={() => {
                    handleApprove(selectedRest.restaurantGuid);
                    setSelectedRestGuid(null);
                  }}
                >
                  Approve Restaurant
                </Button>
              )}
              {selectedRest.approvalStatus === 'APPROVED' && selectedRest.isActive && (
                <Button
                  variant="danger"
                  size="md"
                  onClick={() => {
                    handleDeactivate(selectedRest.restaurantGuid);
                    setSelectedRestGuid(null);
                  }}
                >
                  Deactivate Store
                </Button>
              )}
              {selectedRest.approvalStatus === 'APPROVED' && !selectedRest.isActive && (
                <Button
                  variant="secondary"
                  size="md"
                  onClick={() => {
                    handleActivate(selectedRest.restaurantGuid);
                    setSelectedRestGuid(null);
                  }}
                >
                  Activate Store
                </Button>
              )}
            </div>
          </div>
        )}
      </Modal>
    </PageContainer>
  );
};

