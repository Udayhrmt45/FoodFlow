import { useState, type FC } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Modal } from '../common/Modal';
import { Button } from '../common/Button';
import type { FoodCategoryResponse } from '../../types/api';

interface RestaurantFiltersProps {
  categories: FoodCategoryResponse[];
  selectedCategoryGuid: string;
  selectedCategoryName?: string;
  onSelectCategory: (categoryGuid: string) => void;
  selectedCity: string;
  onSelectCity: (city: string) => void;
  cities: string[];
  searchQuery: string;
  onSearchChange: (query: string) => void;
}

const FilterWrapper = styled.div`
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
`;

const SearchRow = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
`;

const SearchInputWrapper = styled.div`
  position: relative;
  flex: 1;
  min-width: 240px;
`;

const SearchInput = styled.input`
  width: 100%;
  padding: 12px 16px 12px 42px;
  border-radius: ${theme.radii.full};
  border: 1px solid ${theme.colors.border};
  background-color: #ffffff;
  outline: none;
  font-size: 14px;
  box-shadow: ${theme.shadows.sm};
  transition: ${theme.transitions.default};

  &:focus {
    border-color: ${theme.colors.primary};
    box-shadow: 0 0 0 3px ${theme.colors.primaryLight};
  }
`;

const SearchIcon = styled.span`
  position: absolute;
  left: 16px;
  top: 50%;
  transform: translateY(-50%);
  color: ${theme.colors.textMuted};
  font-size: 16px;
`;

const CitySelectBox = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: #ffffff;
  border: 1px solid ${theme.colors.border};
  padding: 8px 14px;
  border-radius: ${theme.radii.full};
  box-shadow: ${theme.shadows.sm};
  flex-shrink: 0;
`;

const CityLabel = styled.span`
  font-size: 13px;
  font-weight: 600;
  color: ${theme.colors.textMuted};
`;

const CityDropdown = styled.select`
  border: none;
  background: transparent;
  font-size: 14px;
  font-weight: 700;
  color: ${theme.colors.primary};
  outline: none;
  cursor: pointer;
`;

const FilterPillsRow = styled.div`
  display: flex;
  align-items: center;
  gap: 10px;
  overflow-x: auto;
  padding-bottom: 4px;

  &::-webkit-scrollbar {
    height: 4px;
  }
`;

const PillButton = styled.button<{ $active: boolean }>`
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: ${theme.radii.full};
  font-size: 13px;
  font-weight: 600;
  white-space: nowrap;
  transition: ${theme.transitions.default};
  border: 1px solid
    ${(props) => (props.$active ? theme.colors.primary : theme.colors.border)};
  background-color: ${(props) =>
    props.$active ? theme.colors.primaryLight : '#ffffff'};
  color: ${(props) => (props.$active ? theme.colors.primary : theme.colors.text)};

  &:hover {
    border-color: ${theme.colors.primary};
  }
`;

const MoreCategoriesGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(130px, 1fr));
  gap: 10px;
  padding: 4px 0;
`;

export const RestaurantFilters: FC<RestaurantFiltersProps> = ({
  categories,
  selectedCategoryGuid,
  selectedCategoryName,
  onSelectCategory,
  selectedCity,
  onSelectCity,
  cities,
  searchQuery,
  onSearchChange,
}) => {
  const [showMoreModal, setShowMoreModal] = useState(false);

  // Determine categories that fit in the main filter bar vs modal
  const VISIBLE_COUNT = 6;
  const visibleCategories = categories.slice(0, VISIBLE_COUNT);
  const moreCategories = categories.slice(VISIBLE_COUNT);
  const hasMore = moreCategories.length > 0;

  const isSelectedInMore = Boolean(
    selectedCategoryGuid &&
      moreCategories.some((c) => c.categoryGuid === selectedCategoryGuid)
  );

  return (
    <FilterWrapper>
      <SearchRow>
        <SearchInputWrapper>
          <SearchIcon>🔍</SearchIcon>
          <SearchInput
            type="text"
            placeholder="Search for restaurants, dishes or cuisines..."
            value={searchQuery}
            onChange={(e) => onSearchChange(e.target.value)}
          />
        </SearchInputWrapper>

        {/* City dropdown placed directly where SortSelect previously appeared */}
        <CitySelectBox>
          <CityLabel>📍 City:</CityLabel>
          <CityDropdown
            value={selectedCity}
            onChange={(e) => onSelectCity(e.target.value)}
          >
            {cities.map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </CityDropdown>
        </CitySelectBox>
      </SearchRow>

      <FilterPillsRow>
        {/* Option to clear category filter ("All") */}
        <PillButton
          $active={!selectedCategoryGuid}
          onClick={() => onSelectCategory('')}
        >
          All
        </PillButton>

        {/* Global Food Category Pills */}
        {visibleCategories.map((cat) => {
          const isActive = selectedCategoryGuid === cat.categoryGuid;
          return (
            <PillButton
              key={cat.categoryGuid}
              $active={isActive}
              onClick={() => onSelectCategory(isActive ? '' : cat.categoryGuid)}
            >
              {cat.imageUrl ? (
                <img
                  src={cat.imageUrl}
                  alt={cat.name}
                  style={{ width: '16px', height: '16px', objectFit: 'cover', borderRadius: '50%' }}
                  onError={(e) => {
                    (e.target as HTMLElement).style.display = 'none';
                  }}
                />
              ) : (
                <span>🍽️</span>
              )}
              <span>{cat.name}</span>
            </PillButton>
          );
        })}

        {/* "More" Pill when categories exceed visible count */}
        {hasMore && (
          <PillButton
            $active={isSelectedInMore}
            onClick={() => setShowMoreModal(true)}
          >
            <span>{isSelectedInMore ? `🏷️ ${selectedCategoryName || 'More'}` : 'More'}</span>
            <span style={{ fontSize: '10px' }}>▼</span>
          </PillButton>
        )}
      </FilterPillsRow>

      {/* Reusable Modal for Remaining Categories */}
      {hasMore && (
        <Modal
          isOpen={showMoreModal}
          onClose={() => setShowMoreModal(false)}
          title="More Food Categories"
          maxWidth="520px"
        >
          <MoreCategoriesGrid>
            {moreCategories.map((cat) => {
              const isActive = selectedCategoryGuid === cat.categoryGuid;
              return (
                <PillButton
                  key={cat.categoryGuid}
                  $active={isActive}
                  onClick={() => {
                    onSelectCategory(isActive ? '' : cat.categoryGuid);
                    setShowMoreModal(false);
                  }}
                  style={{ width: '100%', justifyContent: 'flex-start', padding: '10px 14px' }}
                >
                  {cat.imageUrl ? (
                    <img
                      src={cat.imageUrl}
                      alt={cat.name}
                      style={{ width: '18px', height: '18px', objectFit: 'cover', borderRadius: '50%' }}
                      onError={(e) => {
                        (e.target as HTMLElement).style.display = 'none';
                      }}
                    />
                  ) : (
                    <span>🍽️</span>
                  )}
                  <span>{cat.name}</span>
                </PillButton>
              );
            })}
          </MoreCategoriesGrid>

          {isSelectedInMore && (
            <div
              style={{
                display: 'flex',
                justifyContent: 'flex-end',
                marginTop: '16px',
                borderTop: `1px solid ${theme.colors.borderLight}`,
                paddingTop: '12px',
              }}
            >
              <Button
                variant="outline"
                size="sm"
                onClick={() => {
                  onSelectCategory('');
                  setShowMoreModal(false);
                }}
              >
                Clear Category Filter
              </Button>
            </div>
          )}
        </Modal>
      )}
    </FilterWrapper>
  );
};
