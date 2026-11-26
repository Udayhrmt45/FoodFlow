import { useState, type FC, type FormEvent } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import styled from 'styled-components';
import { useAuth } from '../../context/AuthContext';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';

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

export const LoginPage: FC = () => {
  const { login: authLogin } = useAuth();
  const { login: appLogin, addToCart } = useApp();
  const navigate = useNavigate();
  const location = useLocation();

  const locState = location.state as {
    pendingItem?: any;
    restaurant?: any;
    from?: string;
    registeredEmail?: string;
    registrationSuccess?: string;
  } | null;

  const [email, setEmail] = useState(() => locState?.registeredEmail || '');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage] = useState<string | null>(() => locState?.registrationSuccess || null);
  const [loading, setLoading] = useState(false);

  const handlePostAuth = () => {
    if (locState?.pendingItem && locState?.restaurant) {
      addToCart(locState.pendingItem, locState.restaurant);
      navigate(`/restaurants/${locState.restaurant.restaurantGuid}`);
    } else if (locState?.from) {
      navigate(locState.from);
    } else {
      navigate('/restaurants');
    }
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMessage('');
    setLoading(true);

    try {
      const userObj = await authLogin(email, password);
      appLogin(userObj.role, userObj.email, userObj.name);

      if (userObj.role === 'ADMIN') {
        navigate('/admin/restaurants');
      } else if (userObj.role === 'RESTAURANT_OWNER') {
        navigate('/restaurant/orders');
      } else {
        handlePostAuth();
      }
    } catch (err: any) {
      console.error('Customer login error:', err);
      const backendMsg =
        err.response?.data?.message ||
        err.message ||
        'Login failed. Please check your credentials.';
      setErrorMessage(backendMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthContainer>
      <AuthHeader>
        <AppLogo>🍔 FoodFlow</AppLogo>
        <Title>Customer Sign In</Title>
        <Subtitle>Enter your email and password to access your account</Subtitle>
      </AuthHeader>

      {successMessage && <SuccessAlert>{successMessage}</SuccessAlert>}
      {errorMessage && <ErrorAlert>{errorMessage}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Email Address</FormLabel>
          <FormInput
            type="email"
            required
            placeholder="name@example.com"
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
          {loading ? 'Signing In...' : 'Sign In ➔'}
        </Button>
      </form>

      <FooterText>
        Don't have an account? <Link to="/register" state={location.state}>Sign Up</Link>
      </FooterText>

      <FooterText style={{ marginTop: '12px', fontSize: '12px' }}>
        Are you a restaurant partner? <Link to="/restaurant/login">Partner Login</Link>
      </FooterText>
    </AuthContainer>
  );
};
