import { useState, useEffect, type FC } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { theme } from '../../styles/GlobalStyles';
import { RestaurantCard } from '../../components/restaurant/RestaurantCard';
import { Button } from '../../components/common/Button';
import { restaurantApi } from '../../api/restaurantApi';
import { foodCategoryApi } from '../../api/foodCategoryApi';
import { mapRestaurantResponseToRestaurant } from '../../utils/mappers';
import type { Restaurant } from '../../types';
import type { FoodCategoryResponse } from '../../types/api';

const PageContainer = styled.div`
  max-width: 1280px;
  margin: 0 auto;
  padding: 24px 20px 60px;
  display: flex;
  flex-direction: column;
  gap: 48px;
`;

const HeroBanner = styled.div`
  background: linear-gradient(135deg, #1e293b 0%, #0f172a 100%);
  border-radius: ${theme.radii.xl};
  padding: 48px 40px;
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 32px;
  position: relative;
  overflow: hidden;
  box-shadow: ${theme.shadows.lg};

  @media (max-width: 850px) {
    flex-direction: column;
    text-align: center;
    padding: 36px 24px;
  }
`;

const HeroContent = styled.div`
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 580px;
  z-index: 2;

  @media (max-width: 850px) {
    align-items: center;
  }
`;

const HeroBadge = styled.span`
  background-color: ${theme.colors.primaryLight};
  color: ${theme.colors.primary};
  padding: 4px 12px;
  border-radius: ${theme.radii.full};
  font-size: 13px;
  font-weight: 700;
  width: fit-content;

  @media (max-width: 850px) {
    margin: 0 auto;
  }
`;

const HeroTitle = styled.h1`
  font-size: 38px;
  font-weight: 800;
  line-height: 1.2;
  color: #ffffff;
  margin: 0;

  span {
    color: ${theme.colors.primary};
  }

  @media (max-width: 600px) {
    font-size: 28px;
  }
`;

const HeroSubtitle = styled.p`
  font-size: 15px;
  color: #94a3b8;
  line-height: 1.5;
`;

const SearchBarContainer = styled.div`
  display: flex;
  align-items: center;
  gap: 10px;
  background-color: #ffffff;
  padding: 6px 8px 6px 16px;
  border-radius: ${theme.radii.full};
  box-shadow: ${theme.shadows.md};
  width: 100%;
  max-width: 540px;
  margin-top: 6px;

  @media (max-width: 600px) {
    flex-direction: column;
    border-radius: ${theme.radii.lg};
    padding: 12px;
    gap: 8px;
  }
`;

const CitySelectWrapper = styled.div`
  display: flex;
  align-items: center;
  gap: 4px;
  padding-right: 8px;
  border-right: 1px solid ${theme.colors.border};

  @media (max-width: 600px) {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid ${theme.colors.borderLight};
    padding-bottom: 8px;
    justify-content: flex-start;
  }
`;

const CitySelect = styled.select`
  background: transparent;
  border: none;
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.primary};
  outline: none;
  cursor: pointer;
`;

const SearchInput = styled.input`
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  color: ${theme.colors.text};
  background: transparent;
  padding: 8px 4px;

  &::placeholder {
    color: ${theme.colors.textMuted};
  }

  @media (max-width: 600px) {
    width: 100%;
  }
`;

const HeroImage = styled.img`
  width: 360px;
  height: 280px;
  object-fit: cover;
  border-radius: ${theme.radii.lg};
  box-shadow: ${theme.shadows.xl};
  z-index: 2;

  @media (max-width: 850px) {
    width: 100%;
    max-width: 380px;
    height: 220px;
  }
`;

const SectionHeader = styled.div`
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
`;

const SectionTitle = styled.h2`
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const ViewAllLink = styled(Link)`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.primary};
  display: flex;
  align-items: center;
  gap: 4px;

  &:hover {
    text-decoration: underline;
  }
`;

const TwoRowScrollContainer = styled.div`
  display: grid;
  grid-template-rows: repeat(2, auto);
  grid-auto-flow: column;
  grid-auto-columns: minmax(130px, max-content);
  gap: 16px;
  overflow-x: auto;
  padding: 8px 4px 16px;
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;

  &::-webkit-scrollbar {
    height: 6px;
  }
  &::-webkit-scrollbar-thumb {
    background-color: ${theme.colors.border};
    border-radius: ${theme.radii.full};
  }
`;

const CuisineCard = styled.div`
  width: 140px;
  flex-shrink: 0;
  background-color: #ffffff;
  border: 1px solid ${theme.colors.borderLight};
  border-radius: ${theme.radii.lg};
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  text-align: center;
  cursor: pointer;
  box-shadow: ${theme.shadows.sm};
  transition: ${theme.transitions.smooth};

  &:hover {
    transform: translateY(-3px);
    border-color: ${theme.colors.primary};
    box-shadow: ${theme.shadows.md};
  }
`;

const CuisineIcon = styled.div`
  font-size: 36px;
`;

const CuisineName = styled.span`
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const RestaurantsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(290px, 1fr));
  gap: 24px;
`;

const EmptyNotice = styled.div`
  text-align: center;
  padding: 40px;
  background: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  color: ${theme.colors.textMuted};
  font-size: 14px;
`;

export const HomePage: FC = () => {
  const { selectedCity, setSelectedCity, cities } = useApp();
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState('');
  const [backendRestaurants, setBackendRestaurants] = useState<Restaurant[]>([]);
  const [apiCategories, setApiCategories] = useState<FoodCategoryResponse[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchData = async () => {
    setLoading(true);
    setError(null);
    try {
      // Fetch food categories
      const catRes = await foodCategoryApi.getAllFoodCategories();
      if (catRes.success && catRes.data) {
        setApiCategories(catRes.data);
      }

      const params: { city?: string; search?: string } = {};
      if (selectedCity) params.city = selectedCity;
      if (searchQuery.trim()) params.search = searchQuery.trim();

      // Fetch restaurants using Phase 2 city and search query parameters
      const restRes = await restaurantApi.getAllRestaurants(params);
      if (restRes.success && restRes.data) {
        const mapped = restRes.data.map(mapRestaurantResponseToRestaurant);
        setBackendRestaurants(mapped);
      } else if (selectedCity && !searchQuery.trim()) {
        // Fallback to city path endpoint if query param returns empty
        const fallbackRes = await restaurantApi.getRestaurantsByCity(selectedCity);
        if (fallbackRes.success && fallbackRes.data) {
          setBackendRestaurants(fallbackRes.data.map(mapRestaurantResponseToRestaurant));
        } else {
          setBackendRestaurants([]);
        }
      } else {
        setBackendRestaurants([]);
      }
    } catch (err) {
      console.error('Failed to load landing page data from backend', err);
      setBackendRestaurants([]);
      setError('Unable to load restaurants. Please check your connection and try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [selectedCity, searchQuery]);

  // Filter approved restaurants in selected city
  const cityRestaurants = backendRestaurants
    .filter((r) => r.status === 'APPROVED')
    .filter((r) => r.city.toLowerCase() === selectedCity.toLowerCase());

  // Top 4 restaurants for landing page (filtered by backend search)
  const top4Restaurants = [...cityRestaurants]
    .sort((a, b) => b.rating - a.rating)
    .slice(0, 4);

  return (
    <PageContainer>
      <HeroBanner>
        <HeroContent>
          <HeroBadge>Superfast 30-Min Delivery</HeroBadge>
          <HeroTitle>
            Craving delicious meals in <span>{selectedCity}</span>?
          </HeroTitle>
          <HeroSubtitle>
            Explore handcrafted biryanis, wood-fired pizzas, gourmet burgers, and authentic delicacies delivered fast to your doorstep.
          </HeroSubtitle>

          {/* Search Bar + City Dropdown */}
          <SearchBarContainer>
            <CitySelectWrapper>
              <span style={{ fontSize: '14px' }}>📍</span>
              <CitySelect
                value={selectedCity}
                onChange={(e) => setSelectedCity(e.target.value)}
              >
                {cities.map((city) => (
                  <option key={city} value={city}>
                    {city}
                  </option>
                ))}
              </CitySelect>
            </CitySelectWrapper>

            <SearchInput
              type="text"
              placeholder={`Search restaurants or dishes in ${selectedCity}...`}
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  const q = searchQuery.trim();
                  navigate(`/restaurants${q ? `?search=${encodeURIComponent(q)}` : ''}`);
                }
              }}
            />

            <Button
              size="sm"
              onClick={() => {
                const q = searchQuery.trim();
                navigate(`/restaurants${q ? `?search=${encodeURIComponent(q)}` : ''}`);
              }}
            >
              Search
            </Button>
          </SearchBarContainer>
        </HeroContent>

        <HeroImage
          src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&auto=format&fit=crop&q=80"
          alt="Delicious Food"
        />
      </HeroBanner>

      {/* Cuisine categories */}
      <div>
        <SectionHeader>
          <SectionTitle>What's on your mind?</SectionTitle>
          <ViewAllLink to="/restaurants">See all foods ➔</ViewAllLink>
        </SectionHeader>

        <TwoRowScrollContainer>
          {apiCategories.map((cat) => (
            <CuisineCard
              key={cat.categoryGuid}
              onClick={() =>
                navigate(`/restaurants?categoryGuid=${encodeURIComponent(cat.categoryGuid)}`)
              }
            >
              {cat.imageUrl ? (
                <img
                  src={cat.imageUrl}
                  alt={cat.name}
                  style={{ width: '48px', height: '48px', objectFit: 'cover', borderRadius: '50%' }}
                  onError={(e) => {
                    (e.target as HTMLElement).style.display = 'none';
                  }}
                />
              ) : (
                <CuisineIcon>🍔</CuisineIcon>
              )}
              <CuisineName>{cat.name}</CuisineName>
            </CuisineCard>
          ))}
        </TwoRowScrollContainer>
      </div>

      {/* Top 4 Restaurants for Selected City */}
      <div>
        <SectionHeader>
          <SectionTitle>Restaurants in {selectedCity}</SectionTitle>
          <ViewAllLink to="/restaurants">View all in {selectedCity} ({cityRestaurants.length}) ➔</ViewAllLink>
        </SectionHeader>

        {loading ? (
          <EmptyNotice>Loading restaurants...</EmptyNotice>
        ) : error ? (
          <EmptyNotice>
            <div style={{ color: theme.colors.danger, marginBottom: '12px', fontWeight: 600 }}>
              ⚠️ {error}
            </div>
            <Button size="sm" onClick={() => fetchData()}>
              Retry
            </Button>
          </EmptyNotice>
        ) : top4Restaurants.length === 0 ? (
          <EmptyNotice>
            {searchQuery.trim()
              ? `No restaurants found matching "${searchQuery}" in ${selectedCity}.`
              : `No restaurants currently available in ${selectedCity}.`}
          </EmptyNotice>
        ) : (
          <RestaurantsGrid>
            {top4Restaurants.map((restaurant) => (
              <RestaurantCard key={restaurant.restaurantGuid} restaurant={restaurant} />
            ))}
          </RestaurantsGrid>
        )}
      </div>
    </PageContainer>
  );
};

