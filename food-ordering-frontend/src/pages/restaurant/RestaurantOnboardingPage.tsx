import { useState, useEffect, type FC, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useAuth } from '../../context/AuthContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { restaurantApi } from '../../api/restaurantApi';
import type { RestaurantRequest } from '../../types/api';

const PageContainer = styled.div`
  max-width: 680px;
  margin: 40px auto;
  padding: 36px 32px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.lg};
`;

const FormHeader = styled.div`
  text-align: center;
  margin-bottom: 28px;
`;

const AppLogo = styled.div`
  font-size: 32px;
  margin-bottom: 8px;
`;

const Title = styled.h1`
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 6px;
`;

const Subtitle = styled.p`
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

const SectionTitle = styled.h2`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.primary};
  margin: 20px 0 12px;
  border-bottom: 1px solid ${theme.colors.borderLight};
  padding-bottom: 6px;
`;

const FormGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 16px;
`;

const FormRow = styled.div`
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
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
  resize: vertical;
  min-height: 72px;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const ErrorAlert = styled.div`
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  padding: 12px 16px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 20px;
  border: 1px solid #fecaca;
`;

const SuccessAlert = styled.div`
  background-color: #dcfce7;
  color: #166534;
  padding: 12px 16px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 20px;
  border: 1px solid #bbf7d0;
`;

export const RestaurantOnboardingPage: FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [imageUrl, setImageUrl] = useState('');
  const [phone, setPhone] = useState(() => user?.phone || '');
  const [email, setEmail] = useState(() => user?.email || '');
  const [addressLine1, setAddressLine1] = useState('');
  const [addressLine2, setAddressLine2] = useState('');
  const [city, setCity] = useState('Bengaluru');
  const [state, setState] = useState('Karnataka');
  const [pinCode, setPinCode] = useState('');
  const [openingTime, setOpeningTime] = useState('10:00');
  const [closingTime, setClosingTime] = useState('22:00');

  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');
  const [successMsg, setSuccessMsg] = useState('');

  // Check if owner already has an onboarding restaurant
  useEffect(() => {
    let isMounted = true;
    const checkExistingRestaurant = async () => {
      try {
        const res = await restaurantApi.getMyRestaurant();
        if (isMounted && res.success && res.data && res.data.restaurantGuid) {
          navigate('/restaurant/orders', { replace: true });
        }
      } catch (err: any) {
        // Not found (404) or uncreated: owner proceeds with onboarding
      }
    };

    checkExistingRestaurant();
    return () => {
      isMounted = false;
    };
  }, [navigate]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMsg('');
    setSuccessMsg('');

    if (
      !name.trim() ||
      !description.trim() ||
      !phone.trim() ||
      !email.trim() ||
      !addressLine1.trim() ||
      !city.trim() ||
      !state.trim() ||
      !pinCode.trim()
    ) {
      setErrorMsg('Please complete all required fields.');
      return;
    }

    setLoading(true);

    try {
      // Ensure time fields are formatted as HH:mm:ss for backend LocalTime
      const formattedOpening = openingTime.length === 5 ? `${openingTime}:00` : openingTime;
      const formattedClosing = closingTime.length === 5 ? `${closingTime}:00` : closingTime;

      const reqData: RestaurantRequest = {
        name: name.trim(),
        description: description.trim(),
        imageUrl:
          imageUrl.trim() ||
          'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600&auto=format&fit=crop&q=80',
        phone: phone.trim(),
        email: email.trim(),
        addressLine1: addressLine1.trim(),
        addressLine2: addressLine2.trim() || undefined,
        city: city.trim(),
        state: state.trim(),
        pinCode: pinCode.trim(),
        openingTime: formattedOpening,
        closingTime: formattedClosing,
      };

      const res = await restaurantApi.createRestaurant(reqData);

      if (res.success && res.data) {
        const approvalStatus = res.data.approvalStatus || 'PENDING';
        setSuccessMsg(
          `Restaurant application registered successfully! Status: ${approvalStatus}. Redirecting to your dashboard...`
        );
        setTimeout(() => {
          navigate('/restaurant/orders');
        }, 1200);
      } else {
        setErrorMsg(res.message || 'Restaurant onboarding failed. Please verify your details.');
      }
    } catch (err: any) {
      console.error('Restaurant onboarding submission error:', err);
      const backendMsg =
        err.response?.data?.message ||
        err.message ||
        'Restaurant onboarding failed. Please check the provided information and try again.';
      setErrorMsg(backendMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <PageContainer>
      <FormHeader>
        <AppLogo>🏪</AppLogo>
        <Title>Restaurant Onboarding</Title>
        <Subtitle>Submit your establishment details to list your kitchen on FoodFlow</Subtitle>
      </FormHeader>

      {errorMsg && <ErrorAlert>⚠️ {errorMsg}</ErrorAlert>}
      {successMsg && <SuccessAlert>✅ {successMsg}</SuccessAlert>}

      <form onSubmit={handleSubmit}>
        <SectionTitle>1. General Restaurant Information</SectionTitle>

        <FormGroup>
          <FormLabel>Restaurant Name *</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="e.g. Spice Symphony Kitchen"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Description / Tagline *</FormLabel>
          <FormTextarea
            required
            placeholder="e.g. Authentic North Indian curries, kebabs, and handcrafted biryanis"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Restaurant Banner Image URL</FormLabel>
          <FormInput
            type="url"
            placeholder="https://images.unsplash.com/photo-..."
            value={imageUrl}
            onChange={(e) => setImageUrl(e.target.value)}
          />
        </FormGroup>

        <FormRow>
          <FormGroup>
            <FormLabel>Business Phone Number *</FormLabel>
            <FormInput
              type="tel"
              required
              placeholder="+91 98765 00000"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Business Email Address *</FormLabel>
            <FormInput
              type="email"
              required
              placeholder="contact@restaurant.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </FormGroup>
        </FormRow>

        <SectionTitle>2. Location & Operating Address</SectionTitle>

        <FormGroup>
          <FormLabel>Address Line 1 *</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="Door No., Building, Street Name"
            value={addressLine1}
            onChange={(e) => setAddressLine1(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Address Line 2 (Optional)</FormLabel>
          <FormInput
            type="text"
            placeholder="Area, Landmark, Locality"
            value={addressLine2}
            onChange={(e) => setAddressLine2(e.target.value)}
          />
        </FormGroup>

        <FormRow>
          <FormGroup>
            <FormLabel>City *</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="e.g. Bengaluru"
              value={city}
              onChange={(e) => setCity(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>State *</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="e.g. Karnataka"
              value={state}
              onChange={(e) => setState(e.target.value)}
            />
          </FormGroup>
        </FormRow>

        <FormGroup>
          <FormLabel>PIN Code *</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="e.g. 560001"
            value={pinCode}
            onChange={(e) => setPinCode(e.target.value)}
          />
        </FormGroup>

        <SectionTitle>3. Operating Hours</SectionTitle>

        <FormRow>
          <FormGroup>
            <FormLabel>Opening Time *</FormLabel>
            <FormInput
              type="time"
              required
              value={openingTime}
              onChange={(e) => setOpeningTime(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Closing Time *</FormLabel>
            <FormInput
              type="time"
              required
              value={closingTime}
              onChange={(e) => setClosingTime(e.target.value)}
            />
          </FormGroup>
        </FormRow>

        <Button
          type="submit"
          size="lg"
          fullWidth
          style={{ marginTop: '16px' }}
          disabled={loading}
        >
          {loading ? 'Submitting Application...' : 'Submit Restaurant for Approval ➔'}
        </Button>
      </form>
    </PageContainer>
  );
};
