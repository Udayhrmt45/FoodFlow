import { useState, type FC, type FormEvent } from 'react';
import { Link, useNavigate } from 'react-router-dom';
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
  color: ${theme.colors.secondary};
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
    border-color: ${theme.colors.secondary};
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

export const AdminLoginPage: FC = () => {
  const { login: authLogin, logout: authLogout } = useAuth();
  const { login: appLogin } = useApp();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMessage('');
    setLoading(true);

    try {
      const userObj = await authLogin(email, password);
      if (userObj.role !== 'ADMIN') {
        await authLogout();
        setErrorMessage('Unauthorized: Account is not a Platform Administrator.');
        return;
      }
      appLogin(userObj.role, userObj.email, userObj.name);
      navigate('/admin/restaurants');
    } catch (err: any) {
      console.error('Admin login error:', err);
      setErrorMessage(err.message || err.response?.data?.message || 'Login failed. Please check credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthContainer>
      <AuthHeader>
        <AppLogo>⚙️ FoodFlow Admin</AppLogo>
        <Title>Administrator Portal</Title>
        <Subtitle>Platform governance, metrics and restaurant oversight</Subtitle>
      </AuthHeader>

      {errorMessage && <ErrorAlert>{errorMessage}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Admin Email</FormLabel>
          <FormInput
            type="email"
            required
            placeholder="admin@foodapp.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Master Password</FormLabel>
          <FormInput
            type="password"
            required
            placeholder="••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />
        </FormGroup>

        <Button
          variant="secondary"
          type="submit"
          size="lg"
          fullWidth
          style={{ marginTop: '8px' }}
          disabled={loading}
        >
          {loading ? 'Logging In...' : 'Access Admin Directory ➔'}
        </Button>
      </form>

      <div style={{ textAlign: 'center', marginTop: '20px', fontSize: '13px' }}>
        <Link to="/" style={{ color: theme.colors.textMuted }}>← Back to Food App</Link>
      </div>
    </AuthContainer>
  );
};
