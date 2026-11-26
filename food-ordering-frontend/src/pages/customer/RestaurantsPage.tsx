import { useState, useMemo, useEffect, type FC } from 'react';
import { useSearchParams } from 'react-router-dom';
import styled from 'styled-components';
import { useApp } from '../../context/AppContext';
import { RestaurantCard } from '../../components/restaurant/RestaurantCard';
import { RestaurantFilters } from '../../components/restaurant/RestaurantFilters';
import { EmptyState } from '../../components/common/EmptyState';
import { theme } from '../../styles/GlobalStyles';
import { restaurantApi } from '../../api/restaurantApi';
import { foodCategoryApi } from '../../api/foodCategoryApi';
import { mapRestaurantResponseToRestaurant } from '../../utils/mappers';
import type { Restaurant } from '../../types';
import type { FoodCategoryResponse } from '../../types/api';

const PageContainer = styled.div`
  max-width: 1340px;
  margin: 0 auto;
  padding: 24px 20px 60px;
`;

const PageHeader = styled.div`
  margin-bottom: 24px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 16px;
`;

const HeaderLeft = styled.div`
  display: flex;
  flex-direction: column;
  gap: 4px;
`;

const PageTitle = styled.h1`
  font-size: 28px;
  font-weight: 800;
  color: #0f172a;
`;

const PageSubtitle = styled.p`
  font-size: 14px;
  color: #64748b;
`;

const Grid = styled.div`
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 22px;

  @media (max-width: 1140px) {
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
  }

  @media (max-width: 840px) {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 16px;
  }

  @media (max-width: 540px) {
    grid-template-columns: 1fr;
    gap: 16px;
  }
`;

const LoadingNotice = styled.div`
  text-align: center;
  padding: 40px;
  background: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  color: ${theme.colors.textMuted};
  font-size: 14px;
`;

export const RestaurantsPage: FC = () => {
  const { selectedCity, setSelectedCity, cities } = useApp();
  const [searchParams, setSearchParams] = useSearchParams();

  const categoryGuidParam = searchParams.get('categoryGuid') || searchParams.get('category') || '';
  const urlSearch = searchParams.get('search') || '';

  const [searchQuery, setSearchQuery] = useState(urlSearch);
  const [backendRestaurants, setBackendRestaurants] = useState<Restaurant[]>([]);
  const [foodCategories, setFoodCategories] = useState<FoodCategoryResponse[]>([]);
  const [selectedCategoryName, setSelectedCategoryName] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (urlSearch) {
      setSearchQuery(urlSearch);
    }
  }, [urlSearch]);

  const fetchRestaurants = async () => {
    setLoading(true);
    setError(null);
    try {
      const params: { city?: string; foodCategoryGuid?: string; search?: string } = {};
      if (selectedCity) params.city = selectedCity;
      if (categoryGuidParam) params.foodCategoryGuid = categoryGuidParam;
      if (urlSearch.trim()) params.search = urlSearch.trim();

      const [res, allCatsRes] = await Promise.all([
        restaurantApi.getAllRestaurants(params),
        foodCategoryApi.getAllFoodCategories().catch(() => null),
      ]);

      let currentCategories = foodCategories;
      if (allCatsRes && allCatsRes.success && allCatsRes.data) {
        currentCategories = allCatsRes.data;
        setFoodCategories(allCatsRes.data);
      }

      if (categoryGuidParam) {
        const matched = currentCategories.find((c) => c.categoryGuid === categoryGuidParam);
        setSelectedCategoryName(matched ? matched.name : '');
      } else {
        setSelectedCategoryName('');
      }

      if (res.success && res.data) {
        setBackendRestaurants(res.data.map(mapRestaurantResponseToRestaurant));
      } else if (categoryGuidParam && !urlSearch) {
        // Fallback to legacy path endpoint if category search query parameter is empty
        const catRes = await foodCategoryApi.getRestaurantsByFoodCategory(categoryGuidParam);
        if (catRes.success && catRes.data) {
          setBackendRestaurants(catRes.data.map(mapRestaurantResponseToRestaurant));
        } else {
          setBackendRestaurants([]);
        }
      } else if (selectedCity && !urlSearch) {
        // Fallback to city path endpoint if city query parameter is empty
        const cityRes = await restaurantApi.getRestaurantsByCity(selectedCity);
        if (cityRes.success && cityRes.data) {
          setBackendRestaurants(cityRes.data.map(mapRestaurantResponseToRestaurant));
        } else {
          setBackendRestaurants([]);
        }
      } else {
        setBackendRestaurants([]);
      }
    } catch (err) {
      console.error('Error fetching restaurants from backend:', err);
      setBackendRestaurants([]);
      setError('Unable to load restaurants. Please check your network connection and try again.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRestaurants();
  }, [selectedCity, categoryGuidParam, urlSearch]);

  const activeRestaurants = backendRestaurants;

  const handleSelectCategory = (guid: string) => {
    if (!guid) {
      searchParams.delete('categoryGuid');
      searchParams.delete('category');
    } else {
      searchParams.set('categoryGuid', guid);
      searchParams.delete('category');
    }
    setSearchParams(searchParams);
  };

  const handleSearchChange = (q: string) => {
    setSearchQuery(q);
    if (q.trim()) {
      searchParams.set('search', q.trim());
    } else {
      searchParams.delete('search');
    }
    setSearchParams(searchParams);
  };

  const filteredRestaurants = useMemo(() => {
    return activeRestaurants
      .filter((r) => r.status === 'APPROVED')
      .filter((r) => (!selectedCity || r.city.toLowerCase() === selectedCity.toLowerCase()));
  }, [activeRestaurants, selectedCity]);

  return (
    <PageContainer>
      <PageHeader>
        <HeaderLeft>
          <PageTitle>Restaurants in {selectedCity}</PageTitle>
          <PageSubtitle>
            Showing {filteredRestaurants.length} restaurants with online food delivery
          </PageSubtitle>
        </HeaderLeft>
      </PageHeader>

      <RestaurantFilters
        categories={foodCategories}
        selectedCategoryGuid={categoryGuidParam}
        selectedCategoryName={selectedCategoryName}
        onSelectCategory={handleSelectCategory}
        selectedCity={selectedCity}
        onSelectCity={setSelectedCity}
        cities={cities}
        searchQuery={searchQuery}
        onSearchChange={handleSearchChange}
      />

      {categoryGuidParam && (
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            padding: '12px 18px',
            backgroundColor: theme.colors.primaryLight,
            borderRadius: theme.radii.lg,
            border: `1px solid ${theme.colors.primary}`,
            marginBottom: '20px',
          }}
        >
          <div style={{ fontSize: '14px', fontWeight: 700, color: theme.colors.primary }}>
            🏷️ Category Filter Applied: <span>{selectedCategoryName || 'Selected Food Category'}</span>
          </div>
          <button
            type="button"
            onClick={() => {
              searchParams.delete('categoryGuid');
              searchParams.delete('category');
              setSearchParams(searchParams);
            }}
            style={{
              padding: '6px 12px',
              fontSize: '12px',
              fontWeight: 700,
              borderRadius: '20px',
              border: `1px solid ${theme.colors.primary}`,
              backgroundColor: '#ffffff',
              color: theme.colors.primary,
              cursor: 'pointer',
            }}
          >
            ✕ Clear Category Filter
          </button>
        </div>
      )}

      {loading ? (
        <LoadingNotice>Loading restaurants from backend...</LoadingNotice>
      ) : error ? (
        <EmptyState
          icon="⚠️"
          title="Failed to Load Restaurants"
          description={error}
          actionText="Retry"
          onAction={() => fetchRestaurants()}
        />
      ) : filteredRestaurants.length === 0 ? (
        <EmptyState
          icon="🔍"
          title="No Restaurants Found"
          description={`We couldn't find any restaurants in ${selectedCity} matching your filters. Try resetting filters or switching city.`}
          actionText="Reset All Filters"
          onAction={() => {
            handleSearchChange('');
            handleSelectCategory('');
          }}
        />
      ) : (
        <Grid>
          {filteredRestaurants.map((restaurant) => (
            <RestaurantCard key={restaurant.restaurantGuid} restaurant={restaurant} />
          ))}
        </Grid>
      )}
    </PageContainer>
  );
};

