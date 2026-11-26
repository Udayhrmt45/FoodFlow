
import { useEffect, useState, type FC } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import styled from 'styled-components';

import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import type { PaymentMethod, Address } from '../../types';
import { Button } from '../../components/common/Button';
import { BillSummary } from '../../components/cart/BillSummary';

import { addressApi } from '../../api/addressApi';
import { orderApi } from '../../api/orderApi';
import { mapAddressResponseToAddress } from '../../utils/mappers';


// ============================================================
// Styled Components
// ============================================================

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

const CheckoutGrid = styled.div`
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 28px;

  @media (max-width: 850px) {
    grid-template-columns: 1fr;
  }
`;

const StepsColumn = styled.div`
  display: flex;
  flex-direction: column;
  gap: 24px;
`;

const SectionCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 24px;
  box-shadow: ${theme.shadows.sm};
`;

const SectionHeader = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 18px;
`;

const StepNumber = styled.div`
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background-color: ${theme.colors.primary};
  color: #ffffff;
  font-size: 14px;
  font-weight: 800;
  display: flex;
  align-items: center;
  justify-content: center;
`;

const SectionTitle = styled.h2`
  font-size: 18px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const AddressOptionList = styled.div`
  display: flex;
  flex-direction: column;
  gap: 12px;
`;

const AddressOptionCard = styled.div<{ $selected: boolean }>`
  border: 2px solid
    ${(props) =>
      props.$selected
        ? theme.colors.primary
        : theme.colors.borderLight};

  background-color: ${(props) =>
    props.$selected ? theme.colors.primaryLight : '#ffffff'};

  border-radius: ${theme.radii.md};
  padding: 14px;
  cursor: pointer;
  transition: ${theme.transitions.default};

  &:hover {
    border-color: ${theme.colors.primary};
  }
`;

const AddressLabel = styled.div`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 4px;
`;

const AddressText = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
`;

const PaymentOptionGrid = styled.div`
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  margin-bottom: 16px;

  @media (max-width: 550px) {
    grid-template-columns: 1fr;
  }
`;

const PaymentOption = styled.div<{ $selected: boolean }>`
  border: 2px solid
    ${(props) =>
      props.$selected
        ? theme.colors.primary
        : theme.colors.borderLight};

  background-color: ${(props) =>
    props.$selected ? theme.colors.primaryLight : '#ffffff'};

  border-radius: ${theme.radii.md};
  padding: 16px;
  cursor: pointer;

  display: flex;
  align-items: center;
  gap: 12px;

  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};

  transition: ${theme.transitions.default};

  &:hover {
    border-color: ${theme.colors.primary};
  }
`;

const PaymentDetailsCard = styled.div`
  background-color: ${theme.colors.borderLight};
  padding: 16px;
  border-radius: ${theme.radii.md};
  margin-top: 12px;
  font-size: 13px;
  color: ${theme.colors.text};
`;

const FormInput = styled.input`
  width: 100%;
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  background-color: #ffffff;
  font-size: 13px;
  margin-top: 6px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;


// ============================================================
// Checkout Page
// ============================================================

export const CheckoutPage: FC = () => {
  const {
    cart,
    addresses: appAddresses,
    activeAddress,
    setActiveAddress,
  } = useApp();

  const navigate = useNavigate();

  const [backendAddresses, setBackendAddresses] = useState<Address[]>([]);

  const [selectedAddress, setSelectedAddress] = useState<Address | undefined>(
    activeAddress || undefined
  );

  const [paymentMethod, setPaymentMethod] =
    useState<PaymentMethod>('UPI');

  const [upiId, setUpiId] = useState('customer@upi');

  const [cardNumber, setCardNumber] =
    useState('4242 •••• •••• 4242');

  const [isProcessing, setIsProcessing] = useState(false);

  const [errorMsg, setErrorMsg] = useState('');


  // ==========================================================
  // Fetch customer addresses from backend (active only)
  // ==========================================================

  useEffect(() => {
    let isMounted = true;

    const fetchAddresses = async () => {
      try {
        const res = await addressApi.getAllAddresses();

        if (isMounted && res.success && res.data) {
          const activeOnly = res.data.filter((a) => a.isActive !== false);
          const mapped = activeOnly.map(mapAddressResponseToAddress);

          setBackendAddresses(mapped);

          setSelectedAddress((prev) => {
            if (prev) {
              const stillExists = mapped.find(
                (a) => a.addressGuid === prev.addressGuid
              );
              if (stillExists) return stillExists;
            }
            if (activeAddress) {
              const activeStillValid = mapped.find(
                (a) => a.addressGuid === activeAddress.addressGuid
              );
              if (activeStillValid) return activeStillValid;
            }
            return mapped.length > 0 ? mapped[0] : undefined;
          });

          if (!activeAddress && mapped.length > 0) {
            setActiveAddress(mapped[0]);
          }
        }
      } catch (err) {
        console.error(
          'Error fetching addresses for checkout',
          err
        );
      }
    };

    fetchAddresses();

    return () => {
      isMounted = false;
    };
  }, [activeAddress, setActiveAddress]);


  // ==========================================================
  // Decide which addresses should be displayed
  // ==========================================================

  const addresses =
    backendAddresses.length > 0
      ? backendAddresses
      : appAddresses;


  // ==========================================================
  // Empty cart check
  // ==========================================================

  if (cart.items.length === 0 || !cart.restaurant) {
    return (
      <PageContainer>
        <div
          style={{
            textAlign: 'center',
            padding: '60px 0',
          }}
        >
          <h2>No items in cart for checkout</h2>

          <Link
            to="/restaurants"
            style={{
              color: theme.colors.primary,
              fontWeight: 700,
            }}
          >
            Browse Restaurants
          </Link>
        </div>
      </PageContainer>
    );
  }


  // ==========================================================
  // Place Order
  // ==========================================================

  const handlePlaceOrder = async () => {
    if (!selectedAddress) {
      setErrorMsg('Please select a valid delivery address.');
      return;
    }

    setIsProcessing(true);
    setErrorMsg('');

    try {
      const res = await orderApi.checkoutOrder({
        addressGuid: selectedAddress.addressGuid,
      });

      if (res.success && res.data) {
        const orderGuid = res.data.orderGuid;

        navigate(
          `/payment?orderGuid=${orderGuid}&method=${paymentMethod}`
        );
      } else {
        setErrorMsg(
          res.message || 'Checkout failed. Please select a valid address or try again.'
        );
      }
    } catch (err: any) {
      console.error('Checkout API error:', err);
      const apiMessage =
        err?.response?.data?.message ||
        err?.message ||
        'Checkout failed. Please verify your delivery address and cart, then try again.';
      setErrorMsg(apiMessage);
    } finally {
      setIsProcessing(false);
    }
  };


  // ==========================================================
  // UI
  // ==========================================================

  return (
    <PageContainer>

      <PageTitle>
        Complete Your Order
      </PageTitle>


      {errorMsg && (
        <div
          style={{
            color: theme.colors.danger,
            marginBottom: '16px',
            fontWeight: 600,
          }}
        >
          ⚠️ {errorMsg}
        </div>
      )}


      <CheckoutGrid>

        <StepsColumn>

          {/* ==================================================
              Step 1: Delivery Address
              ================================================== */}

          <SectionCard>

            <SectionHeader>

              <StepNumber>
                1
              </StepNumber>

              <SectionTitle>
                Select Delivery Address
              </SectionTitle>

            </SectionHeader>


            <AddressOptionList>
              {addresses.length === 0 ? (
                <div style={{ padding: '16px', color: theme.colors.textMuted, fontSize: '13px' }}>
                  No delivery address found.{' '}
                  <Link to="/profile" style={{ color: theme.colors.primary, fontWeight: 700 }}>
                    Add an address in your profile
                  </Link>{' '}
                  before placing an order.
                </div>
              ) : (
                addresses.map((addr) => (
                  <AddressOptionCard
                    key={addr.addressGuid}
                    $selected={
                      selectedAddress?.addressGuid ===
                      addr.addressGuid
                    }
                    onClick={() => {
                      setSelectedAddress(addr);
                      setActiveAddress(addr);
                    }}
                  >
                    <AddressLabel>
                      {(() => {
                        const type = (addr.addressType || addr.label || 'HOME').toUpperCase();
                        const icon = type === 'WORK' ? '🏢' : type === 'OTHER' ? '📍' : '🏠';
                        return (
                          <span>
                            {icon} {type}
                          </span>
                        );
                      })()}
                    </AddressLabel>

                    <AddressText>
                      {addr.street},{' '}
                      {addr.landmark
                        ? `${addr.landmark}, `
                        : ''}
                      {addr.city} - {addr.pincode}
                    </AddressText>
                  </AddressOptionCard>
                ))
              )}

            </AddressOptionList>

          </SectionCard>


          {/* ==================================================
              Step 2: Payment Method
              ================================================== */}

          <SectionCard>

            <SectionHeader>

              <StepNumber>
                2
              </StepNumber>

              <SectionTitle>
                Select Payment Option
              </SectionTitle>

            </SectionHeader>


            <PaymentOptionGrid>

              <PaymentOption
                $selected={paymentMethod === 'UPI'}
                onClick={() =>
                  setPaymentMethod('UPI')
                }
              >
                <span>📱</span>

                <span>
                  UPI (GPay, PhonePe, Paytm)
                </span>
              </PaymentOption>


              <PaymentOption
                $selected={paymentMethod === 'CARD'}
                onClick={() =>
                  setPaymentMethod('CARD')
                }
              >
                <span>💳</span>

                <span>
                  Credit / Debit Cards
                </span>
              </PaymentOption>


              <PaymentOption
                $selected={
                  paymentMethod === 'NETBANKING'
                }
                onClick={() =>
                  setPaymentMethod('NETBANKING')
                }
              >
                <span>🏦</span>

                <span>
                  Net Banking
                </span>
              </PaymentOption>


              <PaymentOption
                $selected={paymentMethod === 'COD'}
                onClick={() =>
                  setPaymentMethod('COD')
                }
              >
                <span>💵</span>

                <span>
                  Cash on Delivery
                </span>
              </PaymentOption>

            </PaymentOptionGrid>


            {/* ==================================================
                UPI
                ================================================== */}

            {paymentMethod === 'UPI' && (
              <PaymentDetailsCard>

                <div
                  style={{
                    fontWeight: 600,
                    marginBottom: '4px',
                  }}
                >
                  Enter VPA / UPI ID:
                </div>

                <FormInput
                  type="text"
                  placeholder="e.g. mobile@upi or username@okaxis"
                  value={upiId}
                  onChange={(e) =>
                    setUpiId(e.target.value)
                  }
                />

              </PaymentDetailsCard>
            )}


            {/* ==================================================
                Card
                ================================================== */}

            {paymentMethod === 'CARD' && (
              <PaymentDetailsCard>

                <div
                  style={{
                    fontWeight: 600,
                    marginBottom: '4px',
                  }}
                >
                  Card Number:
                </div>

                <FormInput
                  type="text"
                  placeholder="Card Number"
                  value={cardNumber}
                  onChange={(e) =>
                    setCardNumber(e.target.value)
                  }
                />

              </PaymentDetailsCard>
            )}


            {/* ==================================================
                Net Banking
                ================================================== */}

            {paymentMethod === 'NETBANKING' && (
              <PaymentDetailsCard>

                <div
                  style={{
                    fontWeight: 600,
                    marginBottom: '6px',
                  }}
                >
                  Popular Banks:
                </div>

                <div
                  style={{
                    display: 'flex',
                    gap: '8px',
                    flexWrap: 'wrap',
                  }}
                >

                  {[
                    'HDFC Bank',
                    'ICICI Bank',
                    'SBI',
                    'Axis Bank',
                  ].map((bank) => (

                    <span
                      key={bank}
                      style={{
                        padding: '6px 12px',
                        background: '#ffffff',
                        border: '1px solid #cbd5e1',
                        borderRadius: '6px',
                        fontWeight: 600,
                        cursor: 'pointer',
                      }}
                    >
                      {bank}
                    </span>

                  ))}

                </div>

              </PaymentDetailsCard>
            )}


            {/* ==================================================
                Cash on Delivery
                ================================================== */}

            {paymentMethod === 'COD' && (
              <PaymentDetailsCard>
                💵 Keep cash or UPI QR scan ready at the
                time of doorstep delivery.
              </PaymentDetailsCard>
            )}

          </SectionCard>

        </StepsColumn>


        {/* ====================================================
            Bill Summary
            ==================================================== */}

        <div>

          <BillSummary showCouponInput={false} />


          <div
            style={{
              marginTop: '20px',
            }}
          >

            <Button
              size="lg"
              fullWidth
              disabled={isProcessing || !selectedAddress}
              onClick={handlePlaceOrder}
            >

              {isProcessing
                ? 'Processing Checkout...'
                : `Proceed to Payment (₹${cart.grandTotal}) ➔`}

            </Button>

          </div>

        </div>

      </CheckoutGrid>

    </PageContainer>
  );
};
