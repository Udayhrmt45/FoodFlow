import { useState, type FC } from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';

const HeaderContainer = styled.header`
  position: sticky;
  top: 0;
  z-index: 100;
  background-color: #ffffff;
  border-bottom: 1px solid ${theme.colors.border};
  box-shadow: ${theme.shadows.sm};
`;

const MainNav = styled.div`
  max-width: 1280px;
  margin: 0 auto;
  padding: 12px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;

  @media (max-width: 768px) {
    padding: 12px 16px;
  }
`;

const LeftSection = styled.div`
  display: flex;
  align-items: center;
  gap: 24px;
`;

const Logo = styled(Link)`
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 22px;
  font-weight: 800;
  color: ${theme.colors.primary};
  letter-spacing: -0.5px;

  span {
    color: ${theme.colors.secondary};
  }
`;

const LocationBadge = styled.div`
  display: flex;
  align-items: center;
  gap: 6px;
  background-color: ${theme.colors.borderLight};
  padding: 6px 12px;
  border-radius: ${theme.radii.full};
  font-size: 13px;
  font-weight: 600;
  color: ${theme.colors.text};
  max-width: 260px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;

  @media (max-width: 900px) {
    display: none;
  }
`;

const NavLinks = styled.nav`
  display: flex;
  align-items: center;
  gap: 20px;

  @media (max-width: 768px) {
    display: none;
  }
`;

const NavItem = styled(Link)<{ $active: boolean }>`
  font-size: 14px;
  font-weight: 600;
  color: ${(props) => (props.$active ? theme.colors.primary : theme.colors.text)};
  padding: 6px 0;
  position: relative;
  transition: ${theme.transitions.default};

  &:hover {
    color: ${theme.colors.primary};
  }

  ${(props) =>
    props.$active &&
    `
    &::after {
      content: '';
      position: absolute;
      bottom: -4px;
      left: 0;
      right: 0;
      height: 2px;
      background-color: ${theme.colors.primary};
      border-radius: 2px;
    }
  `}
`;

const RightSection = styled.div`
  display: flex;
  align-items: center;
  gap: 16px;
`;

const CartButton = styled(Link)`
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: ${theme.colors.primaryLight};
  color: ${theme.colors.primary};
  padding: 8px 16px;
  border-radius: ${theme.radii.full};
  font-size: 14px;
  font-weight: 700;
  transition: ${theme.transitions.default};
  position: relative;

  &:hover {
    background-color: ${theme.colors.primary};
    color: #ffffff;
  }
`;

const CartCount = styled.span`
  background-color: ${theme.colors.primary};
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;

  ${CartButton}:hover & {
    background-color: #ffffff;
    color: ${theme.colors.primary};
  }
`;

const UserMenuWrapper = styled.div`
  position: relative;
`;

const UserButton = styled.button`
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: ${theme.radii.full};
  border: 1px solid ${theme.colors.border};
  background-color: #ffffff;
  font-size: 13px;
  font-weight: 600;
  color: ${theme.colors.text};
  transition: ${theme.transitions.default};

  &:hover {
    border-color: ${theme.colors.primary};
  }
`;

const DropdownMenu = styled.div`
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  background-color: #ffffff;
  border-radius: ${theme.radii.md};
  box-shadow: ${theme.shadows.lg};
  border: 1px solid ${theme.colors.border};
  width: 220px;
  overflow: hidden;
  z-index: 200;
  padding: 6px 0;
`;

const DropdownHeader = styled.div`
  padding: 10px 16px;
  border-bottom: 1px solid ${theme.colors.borderLight};
`;

const DropdownUserName = styled.div`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const DropdownUserEmail = styled.div`
  font-size: 12px;
  color: ${theme.colors.textMuted};
  overflow: hidden;
  text-overflow: ellipsis;
`;

const DropdownItem = styled(Link)`
  display: block;
  padding: 8px 16px;
  font-size: 13px;
  color: ${theme.colors.text};
  font-weight: 500;
  transition: ${theme.transitions.default};

  &:hover {
    background-color: ${theme.colors.primaryLight};
    color: ${theme.colors.primary};
  }
`;

const DropdownButton = styled.button`
  display: block;
  width: 100%;
  text-align: left;
  padding: 8px 16px;
  font-size: 13px;
  color: ${theme.colors.danger};
  font-weight: 500;
  transition: ${theme.transitions.default};

  &:hover {
    background-color: ${theme.colors.dangerLight};
  }
`;

const AuthLink = styled(Link)<{ $primary?: boolean }>`
  font-size: 14px;
  font-weight: 700;
  color: ${(props) => (props.$primary ? '#ffffff' : theme.colors.text)};
  background-color: ${(props) => (props.$primary ? theme.colors.primary : 'transparent')};
  padding: ${(props) => (props.$primary ? '8px 16px' : '8px 12px')};
  border-radius: ${theme.radii.full};
  transition: ${theme.transitions.default};

  &:hover {
    color: ${(props) => (props.$primary ? '#ffffff' : theme.colors.primary)};
    background-color: ${(props) => (props.$primary ? theme.colors.primaryHover : theme.colors.primaryLight)};
  }
`;

const MobileNavRow = styled.div`
  display: none;
  overflow-x: auto;
  padding: 8px 16px;
  gap: 16px;
  border-top: 1px solid ${theme.colors.borderLight};
  background-color: #ffffff;

  @media (max-width: 768px) {
    display: flex;
  }
`;

export const Header: FC = () => {
  const { user, cart, selectedCity, logout } = useApp();
  const location = useLocation();
  const navigate = useNavigate();
  const [dropdownOpen, setDropdownOpen] = useState(false);

  const cartItemCount = cart.items.reduce((sum, item) => sum + item.quantity, 0);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <HeaderContainer>
      <MainNav>
        <LeftSection>
          <Logo to={user?.role === 'RESTAURANT_OWNER' ? '/restaurant/orders' : user?.role === 'ADMIN' ? '/admin/restaurants' : '/'}>
            🍔 Food<span>Flow</span>
          </Logo>

          {(!user || user.role === 'CUSTOMER') && (
            <LocationBadge title={`Selected City: ${selectedCity}`}>
              📍 <span>{selectedCity}</span>
            </LocationBadge>
          )}
        </LeftSection>

        {/* Navigation links */}
        <NavLinks>
          {/* Authenticated Customer Navigation: Restaurants, My Orders, Profile */}
          {user && user.role === 'CUSTOMER' && (
            <>
              <NavItem to="/restaurants" $active={location.pathname.startsWith('/restaurants')}>
                Restaurants
              </NavItem>
              <NavItem to="/orders" $active={location.pathname.startsWith('/orders') || location.pathname.startsWith('/tracking')}>
                My Orders
              </NavItem>
              <NavItem to="/profile" $active={location.pathname === '/profile'}>
                Profile
              </NavItem>
            </>
          )}

          {/* Restaurant Owner Navigation */}
          {user && user.role === 'RESTAURANT_OWNER' && (
            <>
              <NavItem to="/restaurant/orders" $active={location.pathname === '/restaurant/orders'}>
                Live Orders
              </NavItem>
              <NavItem to="/restaurant/menu" $active={location.pathname === '/restaurant/menu'}>
                Menu Management
              </NavItem>
              <NavItem to="/restaurant/categories" $active={location.pathname === '/restaurant/categories'}>
                Categories
              </NavItem>
              <NavItem to="/restaurant/profile" $active={location.pathname === '/restaurant/profile'}>
                Restaurant Profile
              </NavItem>
            </>
          )}

          {/* Admin Navigation */}
          {user && user.role === 'ADMIN' && (
            <>
              <NavItem to="/admin/restaurants" $active={location.pathname === '/admin/restaurants'}>
                Manage Restaurants
              </NavItem>
              <NavItem to="/admin/categories" $active={location.pathname === '/admin/categories'}>
                Food Categories
              </NavItem>
            </>
          )}
        </NavLinks>

        <RightSection>
          {/* Authenticated Customer Cart Button */}
          {user && user.role === 'CUSTOMER' && (
            <CartButton to="/cart">
              🛒 Cart
              {cartItemCount > 0 && <CartCount>{cartItemCount}</CartCount>}
            </CartButton>
          )}

          {/* Authenticated User Menu with Logout */}
          {user ? (
            <UserMenuWrapper>
              <UserButton onClick={() => setDropdownOpen(!dropdownOpen)}>
                <span>{user.name.split(' ')[0]}</span>
                <span style={{ fontSize: '10px' }}>▼</span>
              </UserButton>

              {dropdownOpen && (
                <DropdownMenu onClick={() => setDropdownOpen(false)}>
                  <DropdownHeader>
                    <DropdownUserName>{user.name}</DropdownUserName>
                    <DropdownUserEmail>{user.email}</DropdownUserEmail>
                  </DropdownHeader>
                  {user.role === 'CUSTOMER' && (
                    <>
                      <DropdownItem to="/profile">Profile</DropdownItem>
                      <DropdownItem to="/orders">My Orders</DropdownItem>
                      <DropdownItem to="/cart">Cart</DropdownItem>
                    </>
                  )}
                  {user.role === 'RESTAURANT_OWNER' && (
                    <>
                      <DropdownItem to="/restaurant/orders">Order Management</DropdownItem>
                      <DropdownItem to="/restaurant/menu">Edit Menu Items</DropdownItem>
                      <DropdownItem to="/restaurant/profile">Restaurant Settings</DropdownItem>
                    </>
                  )}
                  {user.role === 'ADMIN' && (
                    <>
                      <DropdownItem to="/admin/restaurants">Restaurant Directory</DropdownItem>
                      <DropdownItem to="/admin/categories">Food Categories</DropdownItem>
                    </>
                  )}
                  <DropdownButton onClick={handleLogout}>
                    Logout
                  </DropdownButton>
                </DropdownMenu>
              )}
            </UserMenuWrapper>
          ) : (
            <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
              <NavItem to="/restaurants" $active={location.pathname.startsWith('/restaurants')}>
                Restaurants
              </NavItem>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                <AuthLink to="/login">Sign In</AuthLink>
                <AuthLink to="/register" $primary>Sign Up</AuthLink>
              </div>
            </div>
          )}
        </RightSection>
      </MainNav>

      {/* Mobile Nav row */}
      <MobileNavRow>
        {!user && (
          <>
            <NavItem to="/restaurants" $active={location.pathname.startsWith('/restaurants')}>
              Restaurants
            </NavItem>
            <NavItem to="/register" $active={location.pathname === '/register'}>
              Sign Up
            </NavItem>
            <NavItem to="/login" $active={location.pathname === '/login'}>
              Sign In
            </NavItem>
          </>
        )}

        {user && user.role === 'CUSTOMER' && (
          <>
            <NavItem to="/restaurants" $active={location.pathname.startsWith('/restaurants')}>
              Restaurants
            </NavItem>
            <NavItem to="/orders" $active={location.pathname.startsWith('/orders')}>
              My Orders
            </NavItem>
            <NavItem to="/profile" $active={location.pathname === '/profile'}>
              Profile
            </NavItem>
            <NavItem to="/cart" $active={location.pathname === '/cart'}>
              Cart {cartItemCount > 0 ? `(${cartItemCount})` : ''}
            </NavItem>
            <button
              onClick={handleLogout}
              style={{
                fontSize: '14px',
                fontWeight: 600,
                color: theme.colors.danger,
                padding: '6px 0',
              }}
            >
              Logout
            </button>
          </>
        )}

        {user && user.role === 'RESTAURANT_OWNER' && (
          <>
            <NavItem to="/restaurant/orders" $active={location.pathname === '/restaurant/orders'}>
              Orders
            </NavItem>
            <NavItem to="/restaurant/menu" $active={location.pathname === '/restaurant/menu'}>
              Menu
            </NavItem>
            <NavItem to="/restaurant/profile" $active={location.pathname === '/restaurant/profile'}>
              Profile
            </NavItem>
            <button
              onClick={handleLogout}
              style={{
                fontSize: '14px',
                fontWeight: 600,
                color: theme.colors.danger,
                padding: '6px 0',
              }}
            >
              Logout
            </button>
          </>
        )}

        {user && user.role === 'ADMIN' && (
          <>
            <NavItem to="/admin/restaurants" $active={location.pathname === '/admin/restaurants'}>
              Restaurants
            </NavItem>
            <button
              onClick={handleLogout}
              style={{
                fontSize: '14px',
                fontWeight: 600,
                color: theme.colors.danger,
                padding: '6px 0',
              }}
            >
              Logout
            </button>
          </>
        )}
      </MobileNavRow>
    </HeaderContainer>
  );
};
