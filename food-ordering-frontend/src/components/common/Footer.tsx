import type { FC } from 'react';
import styled from 'styled-components';
import { Link } from 'react-router-dom';
import { theme } from '../../styles/GlobalStyles';

const FooterContainer = styled.footer`
  background-color: ${theme.colors.secondary};
  color: #ffffff;
  padding: 48px 24px 24px;
  margin-top: auto;
`;

const FooterContent = styled.div`
  max-width: 1280px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1fr;
  gap: 36px;

  @media (max-width: 860px) {
    grid-template-columns: 1fr 1fr;
  }

  @media (max-width: 500px) {
    grid-template-columns: 1fr;
  }
`;

const BrandCol = styled.div`
  display: flex;
  flex-direction: column;
  gap: 12px;
`;

const FooterLogo = styled.div`
  font-size: 22px;
  font-weight: 800;
  color: ${theme.colors.primary};

  span {
    color: #ffffff;
  }
`;

const BrandDesc = styled.p`
  font-size: 14px;
  color: #94a3b8;
  line-height: 1.6;
  max-width: 320px;
`;

const FooterCol = styled.div`
  display: flex;
  flex-direction: column;
  gap: 12px;
`;

const ColTitle = styled.h4`
  font-size: 15px;
  font-weight: 700;
  color: #ffffff;
  margin-bottom: 4px;
`;

const FooterLink = styled(Link)`
  font-size: 13px;
  color: #94a3b8;
  transition: ${theme.transitions.default};

  &:hover {
    color: ${theme.colors.primary};
  }
`;

const BottomBar = styled.div`
  max-width: 1280px;
  margin: 36px auto 0;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 12px;
  color: #64748b;
`;

export const Footer: FC = () => {
  return (
    <FooterContainer>
      <FooterContent>
        <BrandCol>
          <FooterLogo>
            🍔 Food<span>Flow</span>
          </FooterLogo>
          <BrandDesc>
            Delicious food from top-rated kitchens delivered super fast to your doorstep. Experience the finest dining at home.
          </BrandDesc>
        </BrandCol>

        <FooterCol>
          <ColTitle>For Customers</ColTitle>
          <FooterLink to="/restaurants">Browse Restaurants</FooterLink>
          <FooterLink to="/orders">Order History</FooterLink>
          <FooterLink to="/profile">Saved Addresses</FooterLink>
          <FooterLink to="/login">Customer Login</FooterLink>
        </FooterCol>

        <FooterCol>
          <ColTitle>For Partners</ColTitle>
          <FooterLink to="/restaurant/register">Partner with us</FooterLink>
          <FooterLink to="/restaurant/login">Restaurant Login</FooterLink>
          <FooterLink to="/restaurant/orders">Merchant Dashboard</FooterLink>
        </FooterCol>

        <FooterCol>
          <ColTitle>Company & Admin</ColTitle>
          <FooterLink to="/admin/login">Admin Console</FooterLink>
          <FooterLink to="/admin/restaurants">Platform Directory</FooterLink>
          <FooterLink to="/">Terms & Conditions</FooterLink>
          <FooterLink to="/">Privacy Policy</FooterLink>
        </FooterCol>
      </FooterContent>

      <BottomBar>
        <div>© {new Date().getFullYear()} FoodFlow Inc. All rights reserved.</div>
        <div>Made with ❤️ for food lovers everywhere</div>
      </BottomBar>
    </FooterContainer>
  );
};
