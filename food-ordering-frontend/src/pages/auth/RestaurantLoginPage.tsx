import { useState, type FC, type FormEvent } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import styled from 'styled-components';
import { useAuth } from '../../context/AuthContext';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { authApi } from '../../api/authApi';
import { restaurantApi } from '../../api/restaurantApi';
import type { User } from '../../types';

const AuthContainer = styled.div`
  max-width: 440px;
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

const AppLogo = styled.div`
  font-size: 28px;
  font-weight: 800;
  color: ${theme.colors.primary};
  margin-bottom: 8px;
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

const ErrorAlert = styled.div`
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 16px;
`;

const SuccessAlert = styled.div`
  background-color: #dcfce7;
  color: #166534;
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  margin-bottom: 16px;
  border: 1px solid #bbf7d0;
`;

const FooterText = styled.div`
  text-align: center;
  margin-top: 20px;
  font-size: 13px;
  color: ${theme.colors.textMuted};

  a {
    color: ${theme.colors.primary};
    font-weight: 700;
  }
`;

export const RestaurantLoginPage: FC = () => {
  const { setDirectAuth } = useAuth();
  const { login: appLogin } = useApp();
  const navigate = useNavigate();
  const location = useLocation();

  const locState = location.state as {
    registeredEmail?: string;
    registrationSuccess?: string;
  } | null;

  const [email, setEmail] = useState(() => locState?.registeredEmail || '');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage] = useState<string | null>(() => locState?.registrationSuccess || null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMessage('');

    if (!email.trim() || !password) {
      setErrorMessage('Please enter both email and password.');
      return;
    }

    setLoading(true);

    try {
      const res = await authApi.login({ email: email.trim(), password });

      if (res.success && res.data) {
        const token = res.data.token;
        const userRole = res.data.role;

        if (userRole !== 'RESTAURANT_OWNER') {
          setErrorMessage('Access denied: Account is not a registered Restaurant Owner.');
          setLoading(false);
          return;
        }

        const userObj: User = {
          userGuid: res.data.userGuid,
          name: res.data.name,
          email: res.data.email,
          phone: res.data.phone,
          role: 'RESTAURANT_OWNER',
        };

        // Establish real authentication state with token
        setDirectAuth(userObj, token);
        appLogin('RESTAURANT_OWNER', userObj.email, userObj.name);

        // Check if the owner has already registered a restaurant
        try {
          const myRest = await restaurantApi.getMyRestaurant();
          if (myRest.success && myRest.data && myRest.data.restaurantGuid) {
            navigate('/restaurant/orders');
            return;
          }
          // If no restaurant data returned, redirect to onboarding
          navigate('/restaurant/onboarding');
        } catch (restErr: any) {
          if (restErr.response && restErr.response.status === 404) {
            // Genuine 404: owner has no restaurant registered yet -> redirect to onboarding
            navigate('/restaurant/onboarding');
          } else {
            console.warn('Could not verify existing restaurant status, continuing to dashboard:', restErr);
            navigate('/restaurant/orders');
          }
        }
      } else {
        setErrorMessage(res.message || 'Login failed. Please check credentials.');
      }
    } catch (err: any) {
      console.error('Restaurant owner login error:', err);
      const backendMsg =
        err.response?.data?.message || err.message || 'Login failed. Please check your credentials.';
      setErrorMessage(backendMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthContainer>
      <AuthHeader>
        <AppLogo>🏪 FoodFlow Partner</AppLogo>
        <Title>Restaurant Merchant Login</Title>
        <Subtitle>Manage your live orders, menu catalog, and business</Subtitle>
      </AuthHeader>

      {successMessage && <SuccessAlert>{successMessage}</SuccessAlert>}
      {errorMessage && <ErrorAlert>{errorMessage}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Merchant Business Email</FormLabel>
          <FormInput
            type="email"
            required
            placeholder="owner@restaurant.com"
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

        <Button type="submit" size="lg" fullWidth style={{ marginTop: '8px' }} disabled={loading}>
          {loading ? 'Logging In...' : 'Log In to Partner Portal ➔'}
        </Button>
      </form>

      <FooterText>
        Want to list your restaurant? <Link to="/restaurant/register">Register Partner</Link>
      </FooterText>
    </AuthContainer>
  );
};
