import { useEffect, type FC } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { CartItemRow } from '../../components/cart/CartItemRow';
import { BillSummary } from '../../components/cart/BillSummary';
import { EmptyState } from '../../components/common/EmptyState';
import { Button } from '../../components/common/Button';

const PageContainer = styled.div`
  max-width: 1100px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageTitle = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
  margin-bottom: 24px;
`;

const CartGrid = styled.div`
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 28px;

  @media (max-width: 850px) {
    grid-template-columns: 1fr;
  }
`;

const LeftCol = styled.div`
  display: flex;
  flex-direction: column;
  gap: 20px;
`;

const Card = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
`;

const RestaurantHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 16px;
  border-bottom: 1px solid ${theme.colors.borderLight};
  margin-bottom: 16px;
`;

const RestInfo = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
`;

const RestImg = styled.img`
  width: 44px;
  height: 44px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
`;

const RestName = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const RestLocation = styled.div`
  font-size: 12px;
  color: ${theme.colors.textMuted};
`;

const ClearCartBtn = styled.button`
  font-size: 12px;
  color: ${theme.colors.danger};
  font-weight: 600;
  text-decoration: underline;
`;

const AddressCard = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
`;

const AddressInfo = styled.div`
  display: flex;
  flex-direction: column;
  gap: 4px;
`;

const AddressLabel = styled.span`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const AddressDetails = styled.span`
  font-size: 13px;
  color: ${theme.colors.textMuted};
`;

const RightCol = styled.div`
  display: flex;
  flex-direction: column;
  gap: 20px;
`;

export const CartPage: FC = () => {
  const { cart, activeAddress, clearCart, fetchCart } = useApp();
  const navigate = useNavigate();

  useEffect(() => {
    fetchCart();
  }, [fetchCart]);

  if (cart.items.length === 0 || !cart.restaurant) {
    return (
      <PageContainer>
        <EmptyState
          icon="🛒"
          title="Your Cart is Empty"
          description="Looks like you haven't added anything to your cart yet. Explore restaurants and add your favorite meals!"
          actionText="Browse Restaurants"
          onAction={() => navigate('/restaurants')}
        />
      </PageContainer>
    );
  }

  const handleCheckout = () => {
    navigate('/checkout');
  };

  return (
    <PageContainer>
      <PageTitle>Your Food Cart</PageTitle>

      <CartGrid>
        <LeftCol>
          {/* Restaurant & Item list */}
          <Card>
            <RestaurantHeader>
              <RestInfo>
                <RestImg src={cart.restaurant.imageUrl} alt={cart.restaurant.name} />
                <div>
                  <RestName>{cart.restaurant.name}</RestName>
                  <RestLocation>{cart.restaurant.address}</RestLocation>
                </div>
              </RestInfo>

              <ClearCartBtn onClick={clearCart}>Clear Cart</ClearCartBtn>
            </RestaurantHeader>

            <div>
              {cart.items.map((ci) => (
                <CartItemRow key={ci.foodItem.itemGuid} item={ci} />
              ))}
            </div>
          </Card>

          {/* Delivery Address Section */}
          <Card>
            <AddressCard>
              {activeAddress ? (
                <AddressInfo>
                  <AddressLabel>📍 Deliver to: {activeAddress.label}</AddressLabel>
                  <AddressDetails>
                    {activeAddress.street}, {activeAddress.city} - {activeAddress.pincode}
                  </AddressDetails>
                </AddressInfo>
              ) : (
                <AddressInfo>
                  <AddressLabel>📍 Delivery Address</AddressLabel>
                  <AddressDetails>
                    No delivery address selected. Please add an address to proceed.
                  </AddressDetails>
                </AddressInfo>
              )}

              <Link to="/profile" style={{ fontSize: '13px', fontWeight: 700, color: theme.colors.primary }}>
                {activeAddress ? 'Change' : 'Add Address'}
              </Link>
            </AddressCard>
          </Card>
          
        </LeftCol>

        <RightCol>
          <BillSummary />

          <Button size="lg" fullWidth onClick={handleCheckout}>
            Proceed to Checkout (₹{cart.grandTotal}) ➔
          </Button>
        </RightCol>
      </CartGrid>
    </PageContainer>
  );
};
