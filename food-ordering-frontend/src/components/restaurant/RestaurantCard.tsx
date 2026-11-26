import type { FC } from 'react';
import { Link } from 'react-router-dom';
import styled from 'styled-components';
import type { Restaurant } from '../../types';
import { theme } from '../../styles/GlobalStyles';

interface RestaurantCardProps {
  restaurant: Restaurant;
}

const Card = styled(Link)`
  display: flex;
  flex-direction: column;
  background-color: ${theme.colors.surface};
  border-radius: ${theme.radii.lg};
  overflow: hidden;
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.sm};
  transition: ${theme.transitions.smooth};
  position: relative;
  height: 100%;
  text-decoration: none;

  &:hover {
    transform: translateY(-4px);
    box-shadow: ${theme.shadows.lg};
    border-color: ${theme.colors.border};
  }
`;

const ImageContainer = styled.div`
  position: relative;
  width: 100%;
  height: 175px;
  overflow: hidden;
  background-color: #f1f5f9;
`;

const RestaurantImage = styled.img`
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;

  ${Card}:hover & {
    transform: scale(1.05);
  }
`;

const BadgeOverlay = styled.div`
  position: absolute;
  bottom: 12px;
  left: 12px;
  background: rgba(15, 23, 42, 0.85);
  backdrop-filter: blur(4px);
  color: #ffffff;
  padding: 4px 10px;
  border-radius: ${theme.radii.full};
  font-size: 12px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 4px;
`;

const CardContent = styled.div`
  padding: 14px 16px 16px;
  display: flex;
  flex-direction: column;
  flex-grow: 1;
`;

const HeaderRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 6px;
`;

const RestaurantName = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex: 1;
`;

const RatingBadge = styled.span`
  display: inline-flex;
  align-items: center;
  gap: 2px;
  background-color: #16a34a;
  color: #ffffff;
  padding: 2px 7px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
`;

const CuisineList = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  margin-bottom: 10px;
`;

const FooterRow = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 10px;
  border-top: 1px dashed ${theme.colors.borderLight};
  font-size: 12px;
  font-weight: 600;
  color: ${theme.colors.textMuted};
  margin-top: auto;
  gap: 8px;
`;

const LocationText = styled.span`
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 130px;
`;

const CostText = styled.span`
  white-space: nowrap;
  font-weight: 600;
  color: ${theme.colors.textLight};
`;

export const RestaurantCard: FC<RestaurantCardProps> = ({ restaurant }) => {
  return (
    <Card to={`/restaurants/${restaurant.restaurantGuid}`}>
      <ImageContainer>
        <RestaurantImage src={restaurant.imageUrl} alt={restaurant.name} loading="lazy" />
        <BadgeOverlay>
          ⏱️ {restaurant.deliveryTimeMins} mins
        </BadgeOverlay>
      </ImageContainer>

      <CardContent>
        <HeaderRow>
          <RestaurantName title={restaurant.name}>{restaurant.name}</RestaurantName>
          {restaurant.rating > 0 && (
            <RatingBadge>★ {restaurant.rating.toFixed(1)}</RatingBadge>
          )}
        </HeaderRow>

        <CuisineList>{restaurant.cuisines.join(', ')}</CuisineList>

        <FooterRow>
          <LocationText>📍 {restaurant.city}</LocationText>
          {restaurant.costForTwo > 0 && <CostText>₹{restaurant.costForTwo} for two</CostText>}
        </FooterRow>
      </CardContent>
    </Card>
  );
};
