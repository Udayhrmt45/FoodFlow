import { useState, useEffect, type FC, type FormEvent } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { Modal } from '../../components/common/Modal';
import { EmptyState } from '../../components/common/EmptyState';
import { restaurantApi } from '../../api/restaurantApi';
import { menuApi } from '../../api/menuApi';
import { menuCategoryApi } from '../../api/menuCategoryApi';
import { foodItemApi } from '../../api/foodItemApi';
import { mapMenuCategoryResponseToMenuCategory } from '../../utils/mappers';
import type { MenuCategory } from '../../types';

const PageContainer = styled.div`
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px 80px;
`;

const PageHeader = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
`;

const Title = styled.h1`
  font-size: 26px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const CategoriesList = styled.div`
  display: flex;
  flex-direction: column;
  gap: 16px;
`;

const CategoryCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
`;

const CategoryInfo = styled.div`
  display: flex;
  flex-direction: column;
  gap: 4px;
`;

const CategoryName = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const CategoryDesc = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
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

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const RestaurantCategoriesPage: FC = () => {
  const [categories, setCategories] = useState<MenuCategory[]>([]);
  const [categoryItemCounts, setCategoryItemCounts] = useState<Record<string, number>>({});
  const [activeMenuGuid, setActiveMenuGuid] = useState<string>('');
  const [loading, setLoading] = useState<boolean>(true);
  const [saving, setSaving] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const [modalOpen, setModalOpen] = useState(false);
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');

  const fetchCategoriesAndItemCounts = async () => {
    setLoading(true);
    setError(null);
    try {
      const myRest = await restaurantApi.getMyRestaurant();
      if (!myRest.success || !myRest.data) {
        setError('No restaurant profile found.');
        setLoading(false);
        return;
      }

      const restGuid = myRest.data.restaurantGuid;

      let menuGuid = '';
      const menuRes = await menuApi.getMenuByRestaurantGuid(restGuid);
      if (menuRes.success && menuRes.data) {
        menuGuid = menuRes.data.menuGuid;
      } else {
        const createMenuRes = await menuApi.createMenu({
          restaurantGuid: restGuid,
          name: 'Main Menu',
          description: 'Default Restaurant Menu',
        });
        if (createMenuRes.success && createMenuRes.data) {
          menuGuid = createMenuRes.data.menuGuid;
        }
      }

      setActiveMenuGuid(menuGuid);

      if (menuGuid) {
        const catRes = await menuCategoryApi.getMenuCategoriesByMenuGuid(menuGuid);
        if (catRes.success && catRes.data) {
          const rawCats = catRes.data;
          const mappedCats = rawCats.map(mapMenuCategoryResponseToMenuCategory);
          setCategories(mappedCats);

          // Fetch actual food items for each restaurant-specific menu category
          const countPromises = rawCats.map(async (cat) => {
            try {
              const itemsRes = await foodItemApi.getFoodItemsByMenuCategoryGuid(cat.menuCategoryGuid);
              return {
                categoryGuid: cat.menuCategoryGuid,
                count: itemsRes.data ? itemsRes.data.length : 0,
              };
            } catch {
              return { categoryGuid: cat.menuCategoryGuid, count: 0 };
            }
          });

          const results = await Promise.all(countPromises);
          const countsMap: Record<string, number> = {};
          results.forEach((r) => {
            countsMap[r.categoryGuid] = r.count;
          });
          setCategoryItemCounts(countsMap);
        } else {
          setCategories([]);
          setCategoryItemCounts({});
        }
      } else {
        setCategories([]);
        setCategoryItemCounts({});
      }
    } catch (err: any) {
      console.error('Error loading menu categories via API', err);
      setError(err?.response?.data?.message || 'Failed to load menu categories.');
      setCategories([]);
      setCategoryItemCounts({});
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCategoriesAndItemCounts();
  }, []);

  const handleCreate = async (e: FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    setSaving(true);
    setError(null);

    try {
      if (activeMenuGuid) {
        const res = await menuCategoryApi.createMenuCategory({
          menuGuid: activeMenuGuid,
          name: name.trim(),
          description: description.trim() || undefined,
          displayOrder: categories.length + 1,
        });

        if (res.success && res.data) {
          const newCat = mapMenuCategoryResponseToMenuCategory(res.data);
          setCategories((prev) => [...prev, newCat]);
          setCategoryItemCounts((prev) => ({
            ...prev,
            [newCat.categoryGuid]: 0,
          }));
          setName('');
          setDescription('');
          setModalOpen(false);
        } else {
          setError(res.message || 'Failed to create menu category.');
        }
      } else {
        setError('No active menu found to attach category to.');
      }
    } catch (err: any) {
      console.error('Error creating menu category via API', err);
      setError(err?.response?.data?.message || 'Failed to create menu category.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Menu Categories</Title>
          <p style={{ fontSize: '13px', color: theme.colors.textMuted }}>
            Organize your dishes into sections like Starters, Biryanis, Desserts
          </p>
        </div>

        <Button size="md" onClick={() => setModalOpen(true)}>
          + Add Category
        </Button>
      </PageHeader>

      {error && (
        <div
          style={{
            padding: '12px 16px',
            backgroundColor: theme.colors.dangerLight,
            color: theme.colors.danger,
            borderRadius: theme.radii.md,
            fontSize: '13px',
            fontWeight: 600,
            marginBottom: '16px',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
          }}
        >
          <span>⚠️ {error}</span>
          <Button size="sm" variant="outline" onClick={fetchCategoriesAndItemCounts}>
            Retry
          </Button>
        </div>
      )}

      {loading ? (
        <LoadingText>Loading menu categories...</LoadingText>
      ) : categories.length === 0 ? (
        <EmptyState
          icon="📂"
          title="No Categories Yet"
          description="You haven't created any menu categories. Add a category to start organizing your dishes."
          actionText="+ Add Category"
          onAction={() => setModalOpen(true)}
        />
      ) : (
        <CategoriesList>
          {categories.map((cat) => {
            const itemCount = categoryItemCounts[cat.categoryGuid] ?? 0;

            return (
              <CategoryCard key={cat.categoryGuid}>
                <CategoryInfo>
                  <CategoryName>{cat.name}</CategoryName>
                  {cat.description && <CategoryDesc>{cat.description}</CategoryDesc>}
                </CategoryInfo>

                <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
                  <span style={{ fontSize: '13px', fontWeight: 600, color: theme.colors.textMuted }}>
                    {itemCount} {itemCount === 1 ? 'Dish' : 'Dishes'}
                  </span>
                </div>
              </CategoryCard>
            );
          })}
        </CategoriesList>
      )}

      {/* Add Category Modal */}
      <Modal isOpen={modalOpen} onClose={() => setModalOpen(false)} title="Add Menu Category">
        <form onSubmit={handleCreate}>
          <FormGroup>
            <FormLabel>Category Name</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="e.g. Sizzlers & Grills"
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Description (Optional)</FormLabel>
            <FormInput
              type="text"
              placeholder="e.g. Freshly tossed piping hot platters"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </FormGroup>

          <div style={{ marginTop: '20px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
            <Button variant="ghost" type="button" onClick={() => setModalOpen(false)}>
              Cancel
            </Button>
            <Button variant="primary" type="submit" disabled={saving}>
              {saving ? 'Saving...' : 'Save Category'}
            </Button>
          </div>
        </form>
      </Modal>
    </PageContainer>
  );
};
