import { useState, useEffect, type FC, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { Modal } from '../../components/common/Modal';
import { EditProfileModal } from '../../components/common/EditProfileModal';
import { userApi } from '../../api/userApi';
import { addressApi } from '../../api/addressApi';
import { mapUserResponseToUser, mapAddressResponseToAddress } from '../../utils/mappers';
import type { User, Address } from '../../types';
import type { UserResponse, AddressType } from '../../types/api';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
  display: flex;
  flex-direction: column;
  gap: 24px;
`;

const PageTitle = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const Card = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 24px;
  box-shadow: ${theme.shadows.sm};
`;

const UserProfileHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
`;

const UserInfo = styled.div`
  display: flex;
  flex-direction: column;
  gap: 4px;
`;

const UserName = styled.h2`
  font-size: 20px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const UserDetail = styled.span`
  font-size: 13px;
  color: ${theme.colors.textMuted};
`;

const SectionHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
`;

const SectionTitle = styled.h3`
  font-size: 18px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const AddressGrid = styled.div`
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;

  @media (max-width: 650px) {
    grid-template-columns: 1fr;
  }
`;

const AddressCard = styled.div<{ $isActive: boolean }>`
  border: 2px solid ${(props) => (props.$isActive ? theme.colors.primary : theme.colors.borderLight)};
  border-radius: ${theme.radii.md};
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  background-color: ${(props) => (props.$isActive ? theme.colors.primaryLight : '#ffffff')};
  transition: ${theme.transitions.default};
`;

const AddressTopRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
`;

const AddressLabelBadge = styled.div`
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const BadgeIcon = styled.span`
  font-size: 15px;
  display: inline-flex;
  align-items: center;
`;

const CardTopActions = styled.div`
  display: flex;
  align-items: center;
  gap: 6px;
`;

const ActiveBadge = styled.span`
  font-size: 11px;
  font-weight: 700;
  background-color: ${theme.colors.primary};
  color: #ffffff;
  padding: 2px 8px;
  border-radius: ${theme.radii.full};
`;

const AddressBody = styled.div`
  display: flex;
  flex-direction: column;
  gap: 3px;
  word-break: break-word;
`;

const AddressLine = styled.div`
  font-size: 13px;
  color: ${theme.colors.text};
  line-height: 1.4;
`;

const AddressSecondary = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  line-height: 1.4;
`;

const AddressCardActions = styled.div`
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  padding-top: 8px;
  border-top: 1px solid ${theme.colors.borderLight};
  margin-top: auto;
`;

const ActionBtn = styled.button<{ $danger?: boolean }>`
  background: none;
  border: 1px solid ${(props) => (props.$danger ? '#fecaca' : theme.colors.border)};
  color: ${(props) => (props.$danger ? theme.colors.danger : theme.colors.textMuted)};
  padding: 4px 10px;
  border-radius: ${theme.radii.sm};
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: ${theme.transitions.default};

  &:hover {
    background-color: ${(props) => (props.$danger ? '#fee2e2' : theme.colors.borderLight)};
    color: ${(props) => (props.$danger ? '#b91c1c' : theme.colors.text)};
  }
`;

const FormGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 14px;
`;

const FormLabel = styled.label`
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const FormInput = styled.input`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const TypeSelectorGroup = styled.div`
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 14px;
`;

const TypeOptionButton = styled.button<{ $selected: boolean }>`
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: ${theme.radii.md};
  border: 2px solid
    ${(props) => (props.$selected ? theme.colors.primary : theme.colors.borderLight)};
  background-color: ${(props) =>
    props.$selected ? theme.colors.primaryLight : '#ffffff'};
  color: ${(props) => (props.$selected ? theme.colors.primary : theme.colors.text)};
  font-size: 13px;
  font-weight: 700;
  cursor: pointer;
  transition: ${theme.transitions.default};

  &:hover {
    border-color: ${theme.colors.primary};
  }
`;

const ErrorAlert = styled.div`
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 14px;
`;

const SuccessAlert = styled.div`
  background-color: ${theme.colors.successLight};
  color: ${theme.colors.veg};
  padding: 12px 18px;
  border-radius: ${theme.radii.md};
  font-size: 14px;
  font-weight: 700;
`;

export const ProfilePage: FC = () => {
  const {
    isAuthenticated,
    user: authUser,
    activeAddress,
    setActiveAddress,
    updateCurrentUser,
    updateAddress: updateContextAddress,
    removeAddress: removeContextAddress,
    refreshAddresses: refreshContextAddresses,
  } = useApp();
  const navigate = useNavigate();

  // Modals
  const [modalOpen, setModalOpen] = useState(false);
  const [editingAddress, setEditingAddress] = useState<Address | null>(null);
  const [addressToDelete, setAddressToDelete] = useState<Address | null>(null);
  const [editProfileModalOpen, setEditProfileModalOpen] = useState(false);

  // Data
  const [backendUser, setBackendUser] = useState<User | null>(null);
  const [backendAddresses, setBackendAddresses] = useState<Address[]>([]);
  const [loadingAddresses, setLoadingAddresses] = useState(true);

  // Operation state
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [deleteErrorMsg, setDeleteErrorMsg] = useState<string | null>(null);
  const [profileSuccessMsg, setProfileSuccessMsg] = useState<string | null>(null);
  const [addressSuccessMsg, setAddressSuccessMsg] = useState<string | null>(null);

  // Address form fields
  const [addressType, setAddressType] = useState<AddressType>('HOME');
  const [addressLine1, setAddressLine1] = useState('');
  const [addressLine2, setAddressLine2] = useState('');
  const [landmark, setLandmark] = useState('');
  const [city, setCity] = useState('');
  const [stateVal, setStateVal] = useState('');
  const [pincode, setPincode] = useState('');

  const showNotification = (msg: string) => {
    setAddressSuccessMsg(msg);
    setTimeout(() => setAddressSuccessMsg(null), 4000);
  };

  useEffect(() => {
    if (!isAuthenticated) {
      navigate('/login');
    }
  }, [isAuthenticated, navigate]);

  const loadProfileAndAddresses = async (isMounted = true) => {
    try {
      const meRes = await userApi.getMe();
      if (isMounted && meRes.success && meRes.data) {
        setBackendUser(mapUserResponseToUser(meRes.data));
      }
    } catch (err) {
      console.error('Error fetching user me', err);
    }

    try {
      setLoadingAddresses(true);
      const addrRes = await addressApi.getAllAddresses();
      if (isMounted && addrRes.success && addrRes.data) {
        // Filter active addresses only
        const activeOnly = addrRes.data.filter((a) => a.isActive !== false);
        const mapped = activeOnly.map(mapAddressResponseToAddress);
        setBackendAddresses(mapped);
        if (mapped.length > 0 && !activeAddress) {
          setActiveAddress(mapped[0]);
        }
      }
    } catch (err) {
      console.error('Error fetching user addresses', err);
    } finally {
      if (isMounted) setLoadingAddresses(false);
    }
  };

  useEffect(() => {
    let isMounted = true;
    loadProfileAndAddresses(isMounted);
    return () => {
      isMounted = false;
    };
  }, []);

  const user = backendUser || authUser;
  const addresses = backendAddresses;

  const openAddModal = () => {
    setEditingAddress(null);
    setErrorMsg(null);
    setAddressType('HOME');
    setAddressLine1('');
    setAddressLine2('');
    setLandmark('');
    setCity('');
    setStateVal('');
    setPincode('');
    setModalOpen(true);
  };

  const openEditModal = (addr: Address) => {
    setEditingAddress(addr);
    setErrorMsg(null);
    // Preselect address type (normalized to uppercase)
    const rawType = (addr.addressType || addr.label || 'HOME').toUpperCase();
    const resolvedType: AddressType =
      rawType === 'WORK' ? 'WORK' : rawType === 'OTHER' ? 'OTHER' : 'HOME';
    setAddressType(resolvedType);

    // Pre-populate fields
    setAddressLine1(addr.addressLine1 || addr.street || '');
    setAddressLine2(addr.addressLine2 || '');
    setLandmark(addr.landmark || '');
    setCity(addr.city || '');
    setStateVal(addr.state || '');
    setPincode(addr.pinCode || addr.pincode || '');
    setModalOpen(true);
  };

  const openDeleteModal = (addr: Address) => {
    setAddressToDelete(addr);
    setDeleteErrorMsg(null);
  };

  const closeDeleteModal = () => {
    if (deleting) return;
    setAddressToDelete(null);
    setDeleteErrorMsg(null);
  };

  const handleSaveAddress = async (e: FormEvent) => {
    e.preventDefault();

    if (!addressLine1.trim()) {
      setErrorMsg('Address Line 1 is required.');
      return;
    }
    if (!city.trim()) {
      setErrorMsg('City is required.');
      return;
    }
    if (!stateVal.trim()) {
      setErrorMsg('State is required.');
      return;
    }
    if (!pincode.trim()) {
      setErrorMsg('PIN code is required.');
      return;
    }

    setSaving(true);
    setErrorMsg(null);

    const payload = {
      addressType,
      addressLine1: addressLine1.trim(),
      addressLine2: addressLine2.trim() || undefined,
      landmark: landmark.trim() || undefined,
      city: city.trim(),
      state: stateVal.trim(),
      pinCode: pincode.trim(),
    };

    try {
      if (editingAddress) {
        // PUT /api/addresses/{addressGuid}
        const res = await addressApi.updateAddress(editingAddress.addressGuid, payload);
        if (res.success && res.data) {
          const updated = mapAddressResponseToAddress(res.data);
          setBackendAddresses((prev) =>
            prev.map((a) => (a.addressGuid === updated.addressGuid ? updated : a))
          );
          updateContextAddress(updated);
          setModalOpen(false);
          showNotification('Address updated successfully!');
        } else {
          setErrorMsg(res.message || 'Failed to update address.');
        }
      } else {
        // POST /api/addresses
        const res = await addressApi.createAddress(payload);
        if (res.success && res.data) {
          const newAddr = mapAddressResponseToAddress(res.data);
          setBackendAddresses((prev) => [...prev, newAddr]);
          updateContextAddress(newAddr);
          if (!activeAddress) {
            setActiveAddress(newAddr);
          }
          setModalOpen(false);
          showNotification('Address added successfully!');
        } else {
          setErrorMsg(res.message || 'Failed to create address.');
        }
      }
    } catch (err: any) {
      console.error('Error saving address via API', err);
      const msg =
        err.response?.data?.message ||
        err.message ||
        'Failed to save address. Please check all fields and try again.';
      setErrorMsg(msg);
    } finally {
      setSaving(false);
    }
  };

  const handleConfirmDelete = async () => {
    if (!addressToDelete) return;

    setDeleting(true);
    setDeleteErrorMsg(null);

    try {
      // PATCH /api/addresses/{addressGuid}/status?isActive=false
      const res = await addressApi.updateAddressStatus(addressToDelete.addressGuid, false);
      if (res && res.success !== false) {
        const deletedGuid = addressToDelete.addressGuid;
        // Update local state without permanently deleting database record
        setBackendAddresses((prev) => prev.filter((a) => a.addressGuid !== deletedGuid));
        removeContextAddress(deletedGuid);
        refreshContextAddresses();

        setAddressToDelete(null);
        showNotification('Address removed successfully from your saved addresses.');
      } else {
        setDeleteErrorMsg(res?.message || 'Failed to remove address. Please try again.');
      }
    } catch (err: any) {
      console.error('Error soft-deleting address:', err);
      const msg =
        err.response?.data?.message ||
        err.message ||
        'Failed to remove address. Please try again.';
      setDeleteErrorMsg(msg);
    } finally {
      setDeleting(false);
    }
  };

  const handleProfileUpdated = (updatedUser: UserResponse) => {
    setBackendUser(mapUserResponseToUser(updatedUser));
    updateCurrentUser({
      name: updatedUser.name,
      phone: updatedUser.phone,
      email: updatedUser.email,
    });
    setProfileSuccessMsg('Profile updated successfully!');
    setTimeout(() => setProfileSuccessMsg(null), 4000);
  };

  const renderTypeIcon = (type?: string) => {
    const upper = (type || 'HOME').toUpperCase();
    if (upper === 'WORK') return '🏢';
    if (upper === 'OTHER') return '📍';
    return '🏠';
  };

  const renderTypeLabel = (type?: string) => {
    const upper = (type || 'HOME').toUpperCase();
    if (upper === 'WORK') return 'WORK';
    if (upper === 'OTHER') return 'OTHER';
    return 'HOME';
  };

  return (
    <PageContainer>
      <PageTitle>My Profile</PageTitle>

      {profileSuccessMsg && <SuccessAlert>✓ {profileSuccessMsg}</SuccessAlert>}
      {addressSuccessMsg && <SuccessAlert>✓ {addressSuccessMsg}</SuccessAlert>}

      {/* User Info Card */}
      <Card>
        <UserProfileHeader>
          <UserInfo>
            <UserName>{user?.name || 'Customer'}</UserName>
            <UserDetail>📧 {user?.email}</UserDetail>
            <UserDetail>📱 {user?.phone || 'Not provided'}</UserDetail>
            <UserDetail>
              Role: <strong>{user?.role}</strong>
            </UserDetail>
          </UserInfo>

          <Button
            variant="outline"
            size="sm"
            onClick={() => setEditProfileModalOpen(true)}
          >
            Edit Profile
          </Button>
        </UserProfileHeader>
      </Card>

      {/* Saved Addresses */}
      <Card>
        <SectionHeader>
          <SectionTitle>Saved Delivery Addresses</SectionTitle>
          <Button size="sm" onClick={openAddModal}>
            + Add New Address
          </Button>
        </SectionHeader>

        {loadingAddresses ? (
          <div style={{ textAlign: 'center', padding: '36px 16px', color: theme.colors.textMuted }}>
            Loading your addresses...
          </div>
        ) : addresses.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '36px 16px', color: theme.colors.textMuted }}>
            <p style={{ marginBottom: '14px', fontSize: '14px' }}>
              You have not added any delivery addresses yet.
            </p>
            <Button size="sm" onClick={openAddModal}>
              + Add Your First Address
            </Button>
          </div>
        ) : (
          <AddressGrid>
            {addresses.map((addr) => {
              const isActive = activeAddress?.addressGuid === addr.addressGuid;
              const type = addr.addressType || addr.label;

              return (
                <AddressCard key={addr.addressGuid} $isActive={isActive}>
                  <AddressTopRow>
                    <AddressLabelBadge>
                      <BadgeIcon>{renderTypeIcon(type)}</BadgeIcon>
                      <span>{renderTypeLabel(type)}</span>
                    </AddressLabelBadge>

                    <CardTopActions>
                      {isActive ? (
                        <ActiveBadge>Active</ActiveBadge>
                      ) : (
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => setActiveAddress(addr)}
                        >
                          Set Active
                        </Button>
                      )}
                    </CardTopActions>
                  </AddressTopRow>

                  <AddressBody>
                    <AddressLine>
                      {addr.addressLine1 || addr.street}
                    </AddressLine>
                    {addr.addressLine2 && (
                      <AddressSecondary>{addr.addressLine2}</AddressSecondary>
                    )}
                    {addr.landmark && (
                      <AddressSecondary>Near {addr.landmark}</AddressSecondary>
                    )}
                    <AddressSecondary>
                      {addr.city}
                      {addr.state ? `, ${addr.state}` : ''} - {addr.pinCode || addr.pincode}
                    </AddressSecondary>
                  </AddressBody>

                  <AddressCardActions>
                    <ActionBtn
                      type="button"
                      onClick={() => openEditModal(addr)}
                      aria-label="Edit Address"
                    >
                      ✏️ Edit
                    </ActionBtn>
                    <ActionBtn
                      type="button"
                      $danger
                      onClick={() => openDeleteModal(addr)}
                      aria-label="Remove Address"
                    >
                      🗑️ Remove
                    </ActionBtn>
                  </AddressCardActions>
                </AddressCard>
              );
            })}
          </AddressGrid>
        )}
      </Card>

      {/* Add / Edit Address Modal */}
      <Modal
        isOpen={modalOpen}
        onClose={() => setModalOpen(false)}
        title={editingAddress ? 'Edit Delivery Address' : 'Add New Delivery Address'}
      >
        {errorMsg && <ErrorAlert>⚠️ {errorMsg}</ErrorAlert>}
        <form onSubmit={handleSaveAddress}>
          <FormGroup>
            <FormLabel>Address Type</FormLabel>
            <TypeSelectorGroup>
              <TypeOptionButton
                type="button"
                $selected={addressType === 'HOME'}
                onClick={() => setAddressType('HOME')}
              >
                <span>🏠</span> Home
              </TypeOptionButton>
              <TypeOptionButton
                type="button"
                $selected={addressType === 'WORK'}
                onClick={() => setAddressType('WORK')}
              >
                <span>🏢</span> Work
              </TypeOptionButton>
              <TypeOptionButton
                type="button"
                $selected={addressType === 'OTHER'}
                onClick={() => setAddressType('OTHER')}
              >
                <span>📍</span> Other
              </TypeOptionButton>
            </TypeSelectorGroup>
          </FormGroup>

          <FormGroup>
            <FormLabel>Address Line 1 *</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="Flat / House No / Street Address (e.g. Flat 101, Palm Grove)"
              value={addressLine1}
              onChange={(e) => setAddressLine1(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Address Line 2 (Optional)</FormLabel>
            <FormInput
              type="text"
              placeholder="Apartment, Floor, Building (Optional)"
              value={addressLine2}
              onChange={(e) => setAddressLine2(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Landmark (Optional)</FormLabel>
            <FormInput
              type="text"
              placeholder="e.g. Near Metro Station"
              value={landmark}
              onChange={(e) => setLandmark(e.target.value)}
            />
          </FormGroup>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <FormGroup>
              <FormLabel>City *</FormLabel>
              <FormInput
                type="text"
                required
                placeholder="Bangalore"
                value={city}
                onChange={(e) => setCity(e.target.value)}
              />
            </FormGroup>

            <FormGroup>
              <FormLabel>State *</FormLabel>
              <FormInput
                type="text"
                required
                placeholder="Karnataka"
                value={stateVal}
                onChange={(e) => setStateVal(e.target.value)}
              />
            </FormGroup>
          </div>

          <FormGroup>
            <FormLabel>PIN Code *</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="560001"
              value={pincode}
              onChange={(e) => setPincode(e.target.value)}
            />
          </FormGroup>

          <div style={{ marginTop: '20px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
            <Button
              variant="ghost"
              type="button"
              onClick={() => setModalOpen(false)}
              disabled={saving}
            >
              Cancel
            </Button>
            <Button variant="primary" type="submit" disabled={saving}>
              {saving ? 'Saving...' : editingAddress ? 'Update Address' : 'Save Address'}
            </Button>
          </div>
        </form>
      </Modal>

      {/* Remove Confirmation Modal */}
      <Modal
        isOpen={Boolean(addressToDelete)}
        onClose={closeDeleteModal}
        title="Remove Saved Address?"
        maxWidth="460px"
      >
        <div>
          <p
            style={{
              fontSize: '14px',
              color: theme.colors.text,
              lineHeight: 1.6,
              marginBottom: '16px',
            }}
          >
            Are you sure you want to remove this address? It will be removed from your saved addresses.
          </p>

          {addressToDelete && (
            <div
              style={{
                backgroundColor: theme.colors.borderLight,
                padding: '12px 14px',
                borderRadius: theme.radii.md,
                fontSize: '13px',
                lineHeight: 1.5,
                color: theme.colors.textMuted,
                marginBottom: '20px',
              }}
            >
              <strong style={{ color: theme.colors.text }}>
                {renderTypeIcon(addressToDelete.addressType || addressToDelete.label)}{' '}
                {renderTypeLabel(addressToDelete.addressType || addressToDelete.label)}
              </strong>
              <br />
              {addressToDelete.addressLine1 || addressToDelete.street}
              {addressToDelete.landmark ? `, Near ${addressToDelete.landmark}` : ''}
              <br />
              {addressToDelete.city}
              {addressToDelete.state ? `, ${addressToDelete.state}` : ''} -{' '}
              {addressToDelete.pinCode || addressToDelete.pincode}
            </div>
          )}

          {deleteErrorMsg && (
            <div
              style={{
                padding: '10px 14px',
                backgroundColor: '#fee2e2',
                color: '#b91c1c',
                borderRadius: theme.radii.md,
                fontSize: '13px',
                marginBottom: '20px',
                lineHeight: 1.5,
                border: '1px solid #fecaca',
              }}
            >
              ⚠️ {deleteErrorMsg}
            </div>
          )}

          <div style={{ display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
            <Button
              variant="ghost"
              type="button"
              onClick={closeDeleteModal}
              disabled={deleting}
            >
              Cancel
            </Button>
            <Button
              variant="danger"
              type="button"
              onClick={handleConfirmDelete}
              disabled={deleting}
            >
              {deleting ? 'Removing...' : 'Remove Address'}
            </Button>
          </div>
        </div>
      </Modal>

      <EditProfileModal
        isOpen={editProfileModalOpen}
        onClose={() => setEditProfileModalOpen(false)}
        currentUser={
          user
            ? {
                userGuid: user.userGuid,
                name: user.name,
                email: user.email,
                phone: user.phone,
              }
            : null
        }
        onSuccess={handleProfileUpdated}
      />
    </PageContainer>
  );
};

