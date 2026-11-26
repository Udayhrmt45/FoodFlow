import type { FC } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from './Button';

interface EmptyStateProps {
  icon?: string;
  title: string;
  description: string;
  actionText?: string;
  onAction?: () => void;
}

const Container = styled.div`
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
  background: ${theme.colors.surface};
  border-radius: ${theme.radii.lg};
  border: 1px dashed ${theme.colors.border};
  margin: 20px 0;
`;

const IconWrapper = styled.div`
  font-size: 54px;
  margin-bottom: 16px;
`;

const Title = styled.h3`
  font-size: 20px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 8px;
`;

const Description = styled.p`
  font-size: 14px;
  color: ${theme.colors.textMuted};
  max-width: 420px;
  margin-bottom: 24px;
`;

export const EmptyState: FC<EmptyStateProps> = ({
  icon = '🍽️',
  title,
  description,
  actionText,
  onAction,
}) => {
  return (
    <Container>
      <IconWrapper>{icon}</IconWrapper>
      <Title>{title}</Title>
      <Description>{description}</Description>
      {actionText && onAction && (
        <Button variant="primary" onClick={onAction}>
          {actionText}
        </Button>
      )}
    </Container>
  );
};
