import { useState, type FC, type FormEvent } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { userApi } from '../../api/userApi';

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

export const RegisterPage: FC = () => {
  const navigate = useNavigate();
  const location = useLocation();

  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setErrorMessage('');

    if (!name.trim() || !email.trim() || !password || !phone.trim()) {
      setErrorMessage('Please fill in all required fields.');
      return;
    }

    setLoading(true);

    try {
      const response = await userApi.registerUser({
        name: name.trim(),
        email: email.trim(),
        password,
        phone: phone.trim(),
      });

      if (response.success || response.data) {
        // DO NOT log in automatically or set authenticated state.
        // Redirect to Login page so user can log in manually.
        navigate('/login', {
          state: {
            ...(location.state || {}),
            registeredEmail: email.trim(),
            registrationSuccess: 'Account created successfully! Please sign in with your password.',
          },
        });
      } else {
        setErrorMessage(response.message || 'Registration failed. Please try again.');
      }
    } catch (err: any) {
      console.error('Customer registration error:', err);
      const backendMsg =
        err.response?.data?.message || err.message || 'Registration failed. Please try again.';
      setErrorMessage(backendMsg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <AuthContainer>
      <AuthHeader>
        <AppLogo>🍔 FoodFlow</AppLogo>
        <Title>Create Your Account</Title>
        <Subtitle>Sign up to start ordering your favorite foods</Subtitle>
      </AuthHeader>

      {errorMessage && <ErrorAlert>{errorMessage}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Full Name</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="e.g. John Doe"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Email Address</FormLabel>
          <FormInput
            type="email"
            required
            placeholder="john@example.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Phone Number</FormLabel>
          <FormInput
            type="tel"
            required
            placeholder="+91 98765 43210"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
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
          {loading ? 'Creating Account...' : 'Create Account ➔'}
        </Button>
      </form>

      <FooterText>
        Already have an account? <Link to="/login" state={location.state}>Sign In</Link>
      </FooterText>
    </AuthContainer>
  );
};

