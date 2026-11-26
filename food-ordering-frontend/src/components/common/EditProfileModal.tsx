import { useState, useEffect, type FC, type FormEvent } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Modal } from './Modal';
import { Button } from './Button';
import { userApi } from '../../api/userApi';
import type { UserResponse } from '../../types/api';

interface EditProfileModalProps {
  isOpen: boolean;
  onClose: () => void;
  currentUser: {
    userGuid: string;
    name: string;
    email: string;
    phone: string;
  } | null;
  onSuccess: (updatedUser: UserResponse) => void;
}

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
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 14px;
  outline: none;
  transition: ${theme.transitions.default};

  &:focus {
    border-color: ${theme.colors.primary};
    box-shadow: 0 0 0 3px ${theme.colors.primaryLight};
  }
`;

const ErrorAlert = styled.div`
  background-color: ${theme.colors.dangerLight};
  color: ${theme.colors.danger};
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 16px;
`;

const FormActions = styled.div`
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
`;

export const EditProfileModal: FC<EditProfileModalProps> = ({
  isOpen,
  onClose,
  currentUser,
  onSuccess,
}) => {
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (currentUser && isOpen) {
      setName(currentUser.name || '');
      setEmail(currentUser.email || '');
      setPhone(currentUser.phone || '');
      setError(null);
    }
  }, [currentUser, isOpen]);

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();

    if (!name.trim()) {
      setError('Name is required.');
      return;
    }

    if (!email.trim()) {
      setError('Email is required.');
      return;
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(email.trim())) {
      setError('Please enter a valid email address.');
      return;
    }

    if (!phone.trim()) {
      setError('Phone number is required.');
      return;
    }

    const phoneDigits = phone.replace(/\D/g, '');
    if (phoneDigits.length < 10) {
      setError('Please enter a valid phone number with at least 10 digits.');
      return;
    }

    if (!currentUser?.userGuid) {
      setError('User identifier missing. Please log in again.');
      return;
    }

    setSaving(true);
    setError(null);

    try {
      // Backend PUT /api/users/{userGuid} accepts { name, phone } matching food_ordering_api_contract.txt
      const response = await userApi.updateUser(currentUser.userGuid, {
        name: name.trim(),
        phone: phone.trim(),
      });

      if (response.success && response.data) {
        // Return updated user data, maintaining edited email if returned unchanged
        const updatedData: UserResponse = {
          ...response.data,
          email: response.data.email || email.trim(),
        };
        onSuccess(updatedData);
        onClose();
      } else {
        setError(response.message || 'Failed to update profile.');
      }
    } catch (err: any) {
      console.error('Error updating user profile via API:', err);
      const msg =
        err?.response?.data?.message ||
        err?.message ||
        'An error occurred while updating profile. Please try again.';
      setError(msg);
    } finally {
      setSaving(false);
    }
  };

  const handleCancel = () => {
    if (saving) return;
    setError(null);
    onClose();
  };

  return (
    <Modal isOpen={isOpen} onClose={handleCancel} title="Edit Profile" maxWidth="480px">
      {error && <ErrorAlert>{error}</ErrorAlert>}

      <form onSubmit={handleSubmit}>
        <FormGroup>
          <FormLabel>Full Name *</FormLabel>
          <FormInput
            type="text"
            required
            placeholder="Your Name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            disabled={saving}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Email Address *</FormLabel>
          <FormInput
            type="email"
            required
            placeholder="you@example.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            disabled={saving}
          />
        </FormGroup>

        <FormGroup>
          <FormLabel>Phone Number *</FormLabel>
          <FormInput
            type="tel"
            required
            placeholder="+91 98765 43210"
            value={phone}
            onChange={(e) => setPhone(e.target.value)}
            disabled={saving}
          />
        </FormGroup>

        <FormActions>
          <Button variant="ghost" type="button" onClick={handleCancel} disabled={saving}>
            Cancel
          </Button>
          <Button variant="primary" type="submit" disabled={saving}>
            {saving ? 'Saving...' : 'Save Changes'}
          </Button>
        </FormActions>
      </form>
    </Modal>
  );
};
