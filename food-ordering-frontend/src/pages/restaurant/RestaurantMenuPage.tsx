import { useEffect, useState, type FC } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { Modal } from '../../components/common/Modal';
import { VegNonVegBadge } from '../../components/common/Badge';
import { EmptyState } from '../../components/common/EmptyState';
import { restaurantApi } from '../../api/restaurantApi';
import { menuApi } from '../../api/menuApi';
import { menuCategoryApi } from '../../api/menuCategoryApi';
import { foodItemApi } from '../../api/foodItemApi';
import { foodCategoryApi } from '../../api/foodCategoryApi';
import type { FoodItemResponse, MenuCategoryResponse, FoodCategoryResponse } from '../../types/api';

const PageContainer = styled.div`
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageHeader = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  margin-bottom: 24px;
`;

const Title = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const ControlsBar = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
  background-color: #ffffff;
  padding: 14px 20px;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  margin-bottom: 24px;
`;

const SearchInput = styled.input`
  padding: 10px 16px;
  border-radius: ${theme.radii.full};
  border: 1px solid ${theme.colors.border};
  width: 280px;
  font-size: 13px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const ItemsGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
`;

const ItemCard = styled.div<{ $isAvailable: boolean }>`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
  display: flex;
  flex-direction: column;
  gap: 12px;
  opacity: ${(props) => (props.$isAvailable ? 1 : 0.7)};
  transition: ${theme.transitions.default};
`;

const CardTop = styled.div`
  display: flex;
  gap: 16px;
`;

const DishImage = styled.img`
  width: 90px;
  height: 80px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
  flex-shrink: 0;
`;

const DishInfo = styled.div`
  display: flex;
  flex-direction: column;
  flex: 1;
`;

const DishName = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin-bottom: 4px;
`;

const DishPrice = styled.div`
  font-size: 15px;
  font-weight: 800;
  color: ${theme.colors.secondary};
`;

const Description = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
`;

const CardActions = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid ${theme.colors.borderLight};
  margin-top: auto;
`;

const ToggleSwitch = styled.label`
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
`;

const FormGroup = styled.div`
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 16px;
`;

const FormLabel = styled.label`
  font-size: 13px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const FormInput = styled.input`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;

  &:focus {
    border-color: ${theme.colors.primary};
  }
`;

const FormSelect = styled.select`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;
`;

const FormTextarea = styled.textarea`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;
  min-height: 60px;
`;

export const RestaurantMenuPage: FC = () => {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [categories, setCategories] = useState<MenuCategoryResponse[]>([]);
  const [foodItems, setFoodItems] = useState<FoodItemResponse[]>([]);
  const [globalCategories, setGlobalCategories] = useState<FoodCategoryResponse[]>([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [selectedCat, setSelectedCat] = useState('ALL');

  // Modal State
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<FoodItemResponse | null>(null);

  // Form states
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [price, setPrice] = useState<number>(199);
  const [categoryGuid, setCategoryGuid] = useState('');
  const [selectedGlobalCategoryGuids, setSelectedGlobalCategoryGuids] = useState<string[]>([]);
  const [imageUrl, setImageUrl] = useState('');
  const [formError, setFormError] = useState<string | null>(null);

  const fetchMenuAndItems = async () => {
    try {
      setLoading(true);
      setError(null);

      // 1. Fetch global categories for discovery selection
      const globalCatRes = await foodCategoryApi.getAllFoodCategories();
      if (globalCatRes.success && globalCatRes.data) {
        setGlobalCategories(globalCatRes.data.filter((c) => c.isActive ?? true));
      }

      // 2. Get restaurant
      const restRes = await restaurantApi.getMyRestaurant();
      if (!restRes.data) {
        setError('No restaurant profile found.');
        setLoading(false);
        return;
      }
      const restGuid = restRes.data.restaurantGuid;

      // 3. Get menu
      let menuRes = await menuApi.getMenuByRestaurantGuid(restGuid);
      let menuGuid = menuRes.data?.menuGuid;

      if (!menuGuid) {
        // Create default menu if none exists
        const createMenuRes = await menuApi.createMenu({
          restaurantGuid: restGuid,
          name: 'Main Menu',
          description: 'Standard Restaurant Menu',
        });
        menuGuid = createMenuRes.data.menuGuid;
      }

      // 4. Get categories
      const catRes = await menuCategoryApi.getMenuCategoriesByMenuGuid(menuGuid);
      const fetchedCats = catRes.data || [];
      setCategories(fetchedCats);

      // 5. Fetch food items for all categories
      const itemPromises = fetchedCats.map((cat) =>
        foodItemApi.getFoodItemsByMenuCategoryGuid(cat.menuCategoryGuid)
      );
      const itemResponses = await Promise.all(itemPromises);
      const allFetchedItems: FoodItemResponse[] = itemResponses.flatMap(
        (res) => res.data || []
      );

      setFoodItems(allFetchedItems);
    } catch (err: any) {
      console.error('Failed to load menu data:', err);
      setError('Failed to load restaurant menu catalog.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMenuAndItems();
  }, []);

  const openAddModal = () => {
    setEditingItem(null);
    setName('');
    setDescription('');
    setPrice(199);
    setCategoryGuid(categories[0]?.menuCategoryGuid || '');
    setSelectedGlobalCategoryGuids([]);
    setImageUrl('');
    setFormError(null);
    setIsModalOpen(true);
  };

  const openEditModal = (item: FoodItemResponse) => {
    setEditingItem(item);
    setName(item.name);
    setDescription(item.description || '');
    setPrice(item.price);
    setCategoryGuid(item.menuCategoryGuid);
    setSelectedGlobalCategoryGuids((item as any).foodCategoryGuids || []);
    setImageUrl(item.imageUrl || '');
    setFormError(null);
    setIsModalOpen(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) {
      setFormError('Name is required');
      return;
    }
    if (!categoryGuid) {
      setFormError('Please select or create a menu category first');
      return;
    }

    try {
      if (editingItem) {
        await foodItemApi.updateFoodItem(editingItem.foodItemGuid, {
          name,
          description,
          price: Number(price),
          imageUrl,
          foodCategoryGuids: selectedGlobalCategoryGuids,
        });
      } else {
        await foodItemApi.createFoodItem({
          menuCategoryGuid: categoryGuid,
          name,
          description,
          price: Number(price),
          imageUrl,
          foodCategoryGuids: selectedGlobalCategoryGuids,
        });
      }

      setIsModalOpen(false);
      await fetchMenuAndItems();
    } catch (err: any) {
      console.error('Failed to save food item:', err);
      setFormError(err.response?.data?.message || 'Failed to save food item');
    }
  };

  const toggleAvailability = async (item: FoodItemResponse) => {
    try {
      await foodItemApi.updateFoodItemStatus(item.foodItemGuid, !item.isActive);
      setFoodItems((prev) =>
        prev.map((i) =>
          i.foodItemGuid === item.foodItemGuid ? { ...i, isActive: !i.isActive } : i
        )
      );
    } catch (err: any) {
      console.error('Failed to toggle food item status:', err);
      alert('Failed to update status.');
    }
  };

  const filteredItems = foodItems.filter((item) => {
    if (selectedCat !== 'ALL' && item.menuCategoryGuid !== selectedCat) return false;
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      return (
        item.name.toLowerCase().includes(q) ||
        (item.description && item.description.toLowerCase().includes(q))
      );
    }
    return true;
  });

  if (loading) {
    return (
      <PageContainer>
        <div style={{ textAlign: 'center', padding: '60px', color: theme.colors.textMuted }}>
          Loading menu catalog...
        </div>
      </PageContainer>
    );
  }

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Restaurant Menu Catalog</Title>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
            Manage dishes, pricing, photos, and live in-stock availability
          </p>
        </div>

        <Button size="md" onClick={openAddModal}>
          + Add New Food Item
        </Button>
      </PageHeader>

      {error && (
        <div
          style={{
            padding: '12px 16px',
            backgroundColor: '#fee2e2',
            color: '#dc2626',
            borderRadius: theme.radii.md,
            marginBottom: '20px',
            fontSize: '14px',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
          }}
        >
          <span>⚠️ {error}</span>
          <Button size="sm" variant="outline" onClick={fetchMenuAndItems}>
            Retry
          </Button>
        </div>
      )}

      <ControlsBar>
        <SearchInput
          placeholder="Search items by name..."
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
        />

        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <span style={{ fontSize: '13px', fontWeight: 600 }}>Filter Category:</span>
          <FormSelect
            value={selectedCat}
            onChange={(e) => setSelectedCat(e.target.value)}
            style={{ width: '180px' }}
          >
            <option value="ALL">All Categories</option>
            {categories.map((c) => (
              <option key={c.menuCategoryGuid} value={c.menuCategoryGuid}>
                {c.name}
              </option>
            ))}
          </FormSelect>
        </div>
      </ControlsBar>

      {filteredItems.length === 0 ? (
        <EmptyState
          icon="🍲"
          title="No Food Items"
          description="No dishes match your current filter. Click '+ Add New Food Item' to add items."
          actionText="Add New Item"
          onAction={openAddModal}
        />
      ) : (
        <ItemsGrid>
          {filteredItems.map((item) => (
            <ItemCard key={item.foodItemGuid} $isAvailable={item.isActive}>
              <CardTop>
                <DishImage
                  src={
                    item.imageUrl ||
                    'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=80'
                  }
                  alt={item.name}
                />
                <DishInfo>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginBottom: '4px' }}>
                    <VegNonVegBadge isVeg={true} />
                  </div>
                  <DishName>{item.name}</DishName>
                  <DishPrice>₹{item.price}</DishPrice>
                </DishInfo>
              </CardTop>

              <Description>{item.description}</Description>

              <CardActions>
                <ToggleSwitch>
                  <input
                    type="checkbox"
                    checked={item.isActive}
                    onChange={() => toggleAvailability(item)}
                  />
                  <span>{item.isActive ? 'In Stock' : 'Out of Stock'}</span>
                </ToggleSwitch>

                <div style={{ display: 'flex', gap: '8px' }}>
                  <Button variant="outline" size="sm" onClick={() => openEditModal(item)}>
                    Edit
                  </Button>
                </div>
              </CardActions>
            </ItemCard>
          ))}
        </ItemsGrid>
      )}

      {/* Add / Edit Item Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingItem ? 'Edit Dish Details' : 'Add New Food Item to Menu'}
      >
        {formError && (
          <div
            style={{
              padding: '10px 14px',
              backgroundColor: '#fee2e2',
              color: '#dc2626',
              borderRadius: theme.radii.md,
              marginBottom: '14px',
              fontSize: '13px',
            }}
          >
            {formError}
          </div>
        )}
        <form onSubmit={handleSave}>
          <FormGroup>
            <FormLabel>Dish Name</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="e.g. Paneer Butter Masala"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </FormGroup>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            <FormGroup>
              <FormLabel>Price (₹)</FormLabel>
              <FormInput
                type="number"
                required
                value={price}
                onChange={(e) => setPrice(Number(e.target.value))}
              />
            </FormGroup>

            <FormGroup>
              <FormLabel>Menu Category (Section in Restaurant Menu)</FormLabel>
              <FormSelect
                value={categoryGuid}
                onChange={(e) => setCategoryGuid(e.target.value)}
                disabled={!!editingItem}
              >
                {categories.length === 0 && <option value="">No categories available</option>}
                {categories.map((c) => (
                  <option key={c.menuCategoryGuid} value={c.menuCategoryGuid}>
                    {c.name}
                  </option>
                ))}
              </FormSelect>
            </FormGroup>
          </div>

          <FormGroup>
            <FormLabel>Food Categories (Global Categories for Discovery)</FormLabel>
            {globalCategories.length === 0 ? (
              <div style={{ fontSize: '12px', color: theme.colors.textMuted }}>
                No global food categories available
              </div>
            ) : (
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px', marginTop: '4px' }}>
                {globalCategories.map((gCat) => {
                  const isSelected = selectedGlobalCategoryGuids.includes(gCat.categoryGuid);
                  return (
                    <button
                      type="button"
                      key={gCat.categoryGuid}
                      onClick={() => {
                        if (isSelected) {
                          setSelectedGlobalCategoryGuids(
                            selectedGlobalCategoryGuids.filter((id) => id !== gCat.categoryGuid)
                          );
                        } else {
                          setSelectedGlobalCategoryGuids([
                            ...selectedGlobalCategoryGuids,
                            gCat.categoryGuid,
                          ]);
                        }
                      }}
                      style={{
                        padding: '6px 12px',
                        borderRadius: '20px',
                        fontSize: '12px',
                        fontWeight: 600,
                        border: `1.5px solid ${
                          isSelected ? theme.colors.primary : theme.colors.border
                        }`,
                        backgroundColor: isSelected ? theme.colors.primaryLight : '#ffffff',
                        color: isSelected ? theme.colors.primary : theme.colors.text,
                        cursor: 'pointer',
                        display: 'inline-flex',
                        alignItems: 'center',
                        gap: '4px',
                        transition: 'all 0.2s ease',
                      }}
                    >
                      <span>{isSelected ? '✓' : '+'}</span>
                      <span>{gCat.name}</span>
                    </button>
                  );
                })}
              </div>
            )}
          </FormGroup>

          <FormGroup>
            <FormLabel>Image URL</FormLabel>
            <FormInput
              type="url"
              placeholder="https://images.unsplash.com/..."
              value={imageUrl}
              onChange={(e) => setImageUrl(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Description & Ingredients</FormLabel>
            <FormTextarea
              placeholder="A brief appetizing description of the dish..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </FormGroup>

          <div style={{ marginTop: '20px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
            <Button variant="ghost" type="button" onClick={() => setIsModalOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit">
              {editingItem ? 'Save Changes' : 'Add Item to Menu'}
            </Button>
          </div>
        </form>
      </Modal>
    </PageContainer>
  );
};

