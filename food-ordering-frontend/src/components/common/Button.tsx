import type { FC, ReactNode, ButtonHTMLAttributes } from 'react';
import styled, { css } from 'styled-components';
import { theme } from '../../styles/GlobalStyles';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: 'primary' | 'secondary' | 'outline' | 'danger' | 'ghost';
  size?: 'sm' | 'md' | 'lg';
  fullWidth?: boolean;
  icon?: ReactNode;
}

const variantStyles = {
  primary: css`
    background-color: ${theme.colors.primary};
    color: #ffffff;
    &:hover:not(:disabled) {
      background-color: ${theme.colors.primaryHover};
    }
  `,
  secondary: css`
    background-color: ${theme.colors.secondary};
    color: #ffffff;
    &:hover:not(:disabled) {
      background-color: ${theme.colors.secondaryHover};
    }
  `,
  outline: css`
    background-color: transparent;
    color: ${theme.colors.primary};
    border: 1.5px solid ${theme.colors.primary};
    &:hover:not(:disabled) {
      background-color: ${theme.colors.primaryLight};
    }
  `,
  danger: css`
    background-color: ${theme.colors.danger};
    color: #ffffff;
    &:hover:not(:disabled) {
      background-color: #dc2626;
    }
  `,
  ghost: css`
    background-color: transparent;
    color: ${theme.colors.text};
    &:hover:not(:disabled) {
      background-color: ${theme.colors.borderLight};
    }
  `,
};

const sizeStyles = {
  sm: css`
    padding: 6px 12px;
    font-size: 13px;
    font-weight: 600;
    border-radius: ${theme.radii.sm};
  `,
  md: css`
    padding: 10px 18px;
    font-size: 14px;
    font-weight: 600;
    border-radius: ${theme.radii.md};
  `,
  lg: css`
    padding: 14px 24px;
    font-size: 16px;
    font-weight: 700;
    border-radius: ${theme.radii.lg};
  `,
};

const StyledButton = styled.button<ButtonProps>`
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-family: inherit;
  cursor: pointer;
  border: 1px solid transparent;
  transition: ${theme.transitions.default};
  width: ${(props) => (props.fullWidth ? '100%' : 'auto')};

  ${(props) => variantStyles[props.variant || 'primary']}
  ${(props) => sizeStyles[props.size || 'md']}

  &:disabled {
    opacity: 0.6;
    cursor: not-allowed;
  }

  &:active:not(:disabled) {
    transform: scale(0.98);
  }
`;

export const Button: FC<ButtonProps> = ({
  children,
  variant = 'primary',
  size = 'md',
  fullWidth = false,
  icon,
  ...props
}) => {
  return (
    <StyledButton variant={variant} size={size} fullWidth={fullWidth} {...props}>
      {icon && <span>{icon}</span>}
      {children}
    </StyledButton>
  );
};
