import { useState, type FC, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { userApi } from '../../api/userApi';
import { restaurantApi } from '../../api/restaurantApi';

const AuthContainer = styled.div`
  max-width: 540px;
  margin: 40px auto;
  padding: 36px 32px;
  background-color: #ffffff;
  border-radius: ${theme.radii.xl};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.lg};
`;

const AuthHeader = styled.div`
  text-align: center;
  margin-bottom: 24px;
`;

const Title = styled.h1`
  font-size: 22px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 4px;
`;

const Subtitle = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
`;

const FormGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 16px;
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
  min-height: 70px;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const ErrorAlert = styled.div`
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 16px;
`;

export const RestaurantRegisterPage: FC = () => {
  const navigate = useNavigate();

  const [restaurantName, setRestaurantName] = useState('');
  const [ownerName, setOwnerName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('password123');
  const [phone, setPhone] = useState('');
  const [city, setCity] = useState('Bangalore');
  const [address, setAddress] = useState('');
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState('');

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setErrorMsg('');

    try {
      // Step 1: Register Restaurant Owner User
      const regRes = await userApi.registerRestaurantOwner({
        name: ownerName,
        email,
        password,
        phone,
      });

      if (regRes.success || regRes.data) {
        // Step 2: Register Restaurant Store Details
        try {
          await restaurantApi.createRestaurant({
            name: restaurantName,
            description: `Authentic food served at ${restaurantName}`,
            imageUrl: 'https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600&auto=format&fit=crop&q=80',
            phone,
            email,
            addressLine1: address,
            addressLine2: '',
            city,
            state: 'Karnataka',
            pinCode: '560001',
            openingTime: '10:00:00',
            closingTime: '22:00:00',
          });
        } catch (restErr) {
          console.warn('Restaurant creation API note:', restErr);
        }

        alert('Partner registration submitted successfully! Status: PENDING administrator approval. Please log in with your credentials.');
        navigate('/restaurant/login');
      } else {
        setErrorMsg(regRes.message || 'Registration failed. Please try again.');
      }
    } catch (err: any) {
      console.error('Restaurant owner registration error:', err);
      setErrorMsg(err.response?.data?.message || err.message || 'Registration failed. Please check input values and try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthContainer>
      <AuthHeader>
        <Title>Partner With FoodFlow</Title>
        <Subtitle>Register your restaurant and reach thousands of hungry foodies</Subtitle>
      </AuthHeader>

      {errorMsg && <ErrorAlert>{errorMsg}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Restaurant Name</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="e.g. Spice Symphony"
            value={restaurantName}
            onChange={(e) => setRestaurantName(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Owner / Manager Name</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="e.g. Rajesh Nair"
            value={ownerName}
            onChange={(e) => setOwnerName(e.target.value)}
          />
        </FormGroup>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
          <FormGroup>
            <FormLabel>Email</FormLabel>
            <FormInput
              type="email"
              required
              placeholder="owner@kitchen.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Password</FormLabel>
            <FormInput
              type="password"
              required
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </FormGroup>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
          <FormGroup>
            <FormLabel>Phone</FormLabel>
            <FormInput
              type="tel"
              required
              placeholder="+91 98765 00000"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>City</FormLabel>
            <FormInput
              type="text"
              required
              value={city}
              onChange={(e) => setCity(e.target.value)}
            />
          </FormGroup>
        </div>

        <FormGroup>
          <FormLabel>Complete Restaurant Address</FormLabel>
          <FormTextarea
            required
            placeholder="Door No, Street Name, Area, Landmark"
            value={address}
            onChange={(e) => setAddress(e.target.value)}
          />
        </FormGroup>

        <Button type="submit" size="lg" fullWidth style={{ marginTop: '8px' }} disabled={loading}>
          {loading ? 'Submitting Application...' : 'Submit Restaurant Application ➔'}
        </Button>
      </form>

      <div style={{ textAlign: 'center', marginTop: '20px', fontSize: '13px', color: theme.colors.textMuted }}>
        Already registered? <Link to="/restaurant/login" style={{ color: theme.colors.primary, fontWeight: 700 }}>Log In</Link>
      </div>
    </AuthContainer>
  );
};

