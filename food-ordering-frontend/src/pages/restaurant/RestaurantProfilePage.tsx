import { useState, useEffect, type FC, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { RestaurantStatusBadge } from '../../components/common/Badge';
import { EmptyState } from '../../components/common/EmptyState';
import { EditProfileModal } from '../../components/common/EditProfileModal';
import { restaurantApi } from '../../api/restaurantApi';
import { userApi } from '../../api/userApi';
import { mapRestaurantResponseToRestaurant } from '../../utils/mappers';
import type { Restaurant } from '../../types';
import type { UserResponse } from '../../types/api';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageHeader = styled.div`
  margin-bottom: 24px;
`;

const Title = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const UserProfileCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 24px;
  box-shadow: ${theme.shadows.sm};
  margin-bottom: 24px;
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

const FormCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 28px;
  box-shadow: ${theme.shadows.sm};
`;

const FormGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 18px;
`;

const FormLabel = styled.label`
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const FormInput = styled.input`
  padding: 11px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 14px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const FormTextarea = styled.textarea`
  padding: 11px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 14px;
  outline: none;
  min-height: 80px;
  resize: vertical;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const BannerPreview = styled.img`
  width: 100%;
  height: 180px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
  margin-top: 8px;
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const RestaurantProfilePage: FC = () => {
  const { user, updateRestaurant: updateContextRestaurant, updateCurrentUser } = useApp();
  const navigate = useNavigate();

  const [ownerUser, setOwnerUser] = useState<UserResponse | null>(null);
  const [ownerLoading, setOwnerLoading] = useState<boolean>(true);
  const [ownerSuccessMsg, setOwnerSuccessMsg] = useState<string | null>(null);
  const [editOwnerModalOpen, setEditOwnerModalOpen] = useState(false);

  const [backendRestaurant, setBackendRestaurant] = useState<Restaurant | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [saving, setSaving] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const [saveError, setSaveError] = useState<string | null>(null);

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [address, setAddress] = useState('');
  const [city, setCity] = useState('Bangalore');
  const [openingHours, setOpeningHours] = useState('11:00 AM - 11:00 PM');
  const [imageUrl, setImageUrl] = useState('');
  const [bannerUrl, setBannerUrl] = useState('');
  const [savedSuccess, setSavedSuccess] = useState(false);

  const fetchMyRestaurant = async () => {
    setLoading(true);
    setError(null);
    try {
      const res = await restaurantApi.getMyRestaurant();
      if (res.success && res.data) {
        const mapped = mapRestaurantResponseToRestaurant(res.data);
        setBackendRestaurant(mapped);
        setName(mapped.name);
        setDescription(mapped.description);
        setAddress(mapped.address);
        setCity(mapped.city);
        setOpeningHours(mapped.openingHours);
        setImageUrl(mapped.imageUrl);
        setBannerUrl(mapped.bannerUrl || mapped.imageUrl);
      } else {
        setBackendRestaurant(null);
      }
    } catch (err: any) {
      console.error('Error fetching my restaurant profile', err);
      if (err?.response?.status === 404) {
        setBackendRestaurant(null);
      } else {
        setError(err?.response?.data?.message || 'Failed to load restaurant profile.');
        setBackendRestaurant(null);
      }
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    let isMounted = true;

    const fetchOwnerUser = async () => {
      setOwnerLoading(true);
      try {
        const meRes = await userApi.getMe();
        if (isMounted && meRes.success && meRes.data) {
          setOwnerUser(meRes.data);
        }
      } catch (err) {
        console.error('Error fetching owner user profile via GET /api/users/me', err);
      } finally {
        if (isMounted) setOwnerLoading(false);
      }
    };

    fetchOwnerUser();
    fetchMyRestaurant();

    return () => {
      isMounted = false;
    };
  }, []);

  const restaurant = backendRestaurant;

  if (loading && !restaurant) {
    return (
      <PageContainer>
        <LoadingText>Loading restaurant profile...</LoadingText>
      </PageContainer>
    );
  }

  if (!restaurant) {
    if (error) {
      return (
        <PageContainer>
          <EmptyState
            icon="⚠️"
            title="Failed to Load Restaurant Profile"
            description={error}
            actionText="Retry"
            onAction={fetchMyRestaurant}
          />
        </PageContainer>
      );
    }
    return (
      <PageContainer>
        <EmptyState
          icon="🏪"
          title="No Restaurant Registered"
          description="You have not created a restaurant profile yet. Complete the onboarding registration to start accepting customer orders!"
          actionText="Register Your Restaurant"
          onAction={() => navigate('/restaurant/onboarding')}
        />
      </PageContainer>
    );
  }

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    setSaving(true);
    setSaveError(null);
    setSavedSuccess(false);

    const ownerPhone = ownerUser?.phone || user?.phone || '';
    const ownerEmail = ownerUser?.email || user?.email || restaurant.ownerEmail || '';

    try {
      const res = await restaurantApi.updateRestaurant(restaurant.restaurantGuid, {
        name,
        description,
        imageUrl: imageUrl || restaurant.imageUrl,
        phone: ownerPhone,
        email: ownerEmail,
        addressLine1: address,
        addressLine2: '',
        city,
        state: 'Karnataka',
        pinCode: '560001',
        openingTime: '10:00:00',
        closingTime: '22:00:00',
      });

      if (res.success && res.data) {
        const updated = mapRestaurantResponseToRestaurant(res.data);
        setBackendRestaurant(updated);
        updateContextRestaurant(updated);
        setSavedSuccess(true);
        setTimeout(() => setSavedSuccess(false), 3000);
      } else {
        setSaveError(res.message || 'Failed to update restaurant profile.');
      }
    } catch (err: any) {
      console.error('Error updating restaurant profile via API', err);
      const msg = err?.response?.data?.message || err?.message || 'Failed to update restaurant profile.';
      setSaveError(msg);
    } finally {
      setSaving(false);
    }
  };

  const handleOwnerProfileUpdated = (updatedUser: UserResponse) => {
    setOwnerUser(updatedUser);
    updateCurrentUser({
      name: updatedUser.name,
      phone: updatedUser.phone,
      email: updatedUser.email,
    });
    setOwnerSuccessMsg('Owner profile updated successfully!');
    setTimeout(() => setOwnerSuccessMsg(null), 4000);
  };

  return (
    <PageContainer>
      {/* Owner User Profile Section */}
      {ownerSuccessMsg && (
        <div
          style={{
            backgroundColor: theme.colors.successLight,
            color: theme.colors.veg,
            padding: '12px 18px',
            borderRadius: theme.radii.md,
            fontSize: '14px',
            fontWeight: 700,
            marginBottom: '20px',
          }}
        >
          ✓ {ownerSuccessMsg}
        </div>
      )}

      <UserProfileCard>
        <UserProfileHeader>
          <UserInfo>
            <div
              style={{
                fontSize: '11px',
                fontWeight: 800,
                color: theme.colors.primary,
                textTransform: 'uppercase',
                letterSpacing: '0.5px',
              }}
            >
              Restaurant Owner Account
            </div>
            <UserName>{ownerUser?.name || user?.name || 'Owner'}</UserName>
            <UserDetail>📧 {ownerUser?.email || user?.email}</UserDetail>
            <UserDetail>📱 {ownerUser?.phone || user?.phone || 'Not provided'}</UserDetail>
            <UserDetail>
              Role: <strong>{ownerUser?.role || user?.role || 'RESTAURANT_OWNER'}</strong>
            </UserDetail>
          </UserInfo>

          <Button
            variant="outline"
            size="sm"
            onClick={() => setEditOwnerModalOpen(true)}
            disabled={ownerLoading && !ownerUser && !user}
          >
            Edit Profile
          </Button>
        </UserProfileHeader>
      </UserProfileCard>

      <PageHeader>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <Title>Restaurant Store Profile</Title>
            <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
              Update your store information displayed to hungry customers
            </p>
          </div>
          <RestaurantStatusBadge status={restaurant.status} />
        </div>
      </PageHeader>

      <FormCard>
        {savedSuccess && (
          <div style={{ background: theme.colors.successLight, color: theme.colors.veg, padding: '12px', borderRadius: '8px', marginBottom: '20px', fontWeight: 700 }}>
            ✓ Restaurant details updated successfully!
          </div>
        )}

        {saveError && (
          <div style={{ background: theme.colors.dangerLight, color: theme.colors.danger, padding: '12px', borderRadius: '8px', marginBottom: '20px', fontWeight: 600, fontSize: '13px' }}>
            ⚠️ {saveError}
          </div>
        )}

        <form onSubmit={handleSave}>
          <FormGroup>
            <FormLabel>Restaurant Name</FormLabel>
            <FormInput
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>About / Kitchen Description</FormLabel>
            <FormTextarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </FormGroup>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
            <FormGroup>
              <FormLabel>City</FormLabel>
              <FormInput
                type="text"
                required
                value={city}
                onChange={(e) => setCity(e.target.value)}
              />
            </FormGroup>

            <FormGroup>
              <FormLabel>Operating Hours</FormLabel>
              <FormInput
                type="text"
                placeholder="11:00 AM - 11:30 PM"
                value={openingHours}
                onChange={(e) => setOpeningHours(e.target.value)}
              />
            </FormGroup>
          </div>

          <FormGroup>
            <FormLabel>Full Address</FormLabel>
            <FormInput
              type="text"
              required
              value={address}
              onChange={(e) => setAddress(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Cover / Banner Image URL</FormLabel>
            <FormInput
              type="url"
              value={bannerUrl}
              onChange={(e) => setBannerUrl(e.target.value)}
            />
            {bannerUrl && <BannerPreview src={bannerUrl} alt="Banner Preview" />}
          </FormGroup>

          <div style={{ marginTop: '24px' }}>
            <Button type="submit" size="lg" disabled={saving}>
              {saving ? 'Saving...' : 'Save Profile Changes'}
            </Button>
          </div>
        </form>
      </FormCard>

      <EditProfileModal
        isOpen={editOwnerModalOpen}
        onClose={() => setEditOwnerModalOpen(false)}
        currentUser={
          ownerUser
            ? {
                userGuid: ownerUser.userGuid,
                name: ownerUser.name,
                email: ownerUser.email,
                phone: ownerUser.phone,
              }
            : user
            ? {
                userGuid: user.userGuid,
                name: user.name,
                email: user.email,
                phone: user.phone,
              }
            : null
        }
        onSuccess={handleOwnerProfileUpdated}
      />
    </PageContainer>
  );
};

