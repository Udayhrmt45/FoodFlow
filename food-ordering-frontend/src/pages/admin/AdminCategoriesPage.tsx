import { useEffect, useState, type FC, type FormEvent } from 'react';
import styled from 'styled-components';
import { theme } from '../../styles/GlobalStyles';
import { Button } from '../../components/common/Button';
import { Modal } from '../../components/common/Modal';
import { adminApi } from '../../api/adminApi';
import type { FoodCategoryResponse } from '../../types/api';

const DEFAULT_CATEGORY_IMAGE =
  'https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=500&auto=format&fit=crop&q=80';

// Page Layout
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

const Subtitle = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  margin-top: 4px;
`;

// Search Bar
const SearchBarWrapper = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: #ffffff;
  padding: 12px 16px;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  box-shadow: ${theme.shadows.sm};
  margin-bottom: 28px;
`;

const SearchInputContainer = styled.div`
  position: relative;
  flex: 1;
  display: flex;
  align-items: center;
`;

const SearchIcon = styled.span`
  position: absolute;
  left: 14px;
  font-size: 15px;
  color: ${theme.colors.textLight};
  pointer-events: none;
`;

const SearchInput = styled.input`
  width: 100%;
  padding: 10px 40px 10px 38px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 14px;
  outline: none;
  background-color: ${theme.colors.background};
  color: ${theme.colors.text};
  transition: ${theme.transitions.default};

  &:focus {
    border-color: ${theme.colors.primary};
    background-color: #ffffff;
    box-shadow: 0 0 0 3px rgba(255, 82, 0, 0.1);
  }

  &::placeholder {
    color: ${theme.colors.textLight};
  }
`;

const ClearSearchButton = styled.button`
  position: absolute;
  right: 12px;
  background: transparent;
  border: none;
  color: ${theme.colors.textLight};
  cursor: pointer;
  font-size: 14px;
  width: 24px;
  height: 24px;
  border-radius: ${theme.radii.full};
  display: flex;
  align-items: center;
  justify-content: center;
  transition: ${theme.transitions.default};

  &:hover {
    color: ${theme.colors.text};
    background-color: ${theme.colors.borderLight};
  }
`;

// Notifications / Alerts
const NotificationBanner = styled.div<{ $type: 'success' | 'error' }>`
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 18px;
  border-radius: ${theme.radii.md};
  margin-bottom: 24px;
  font-size: 14px;
  font-weight: 500;
  background-color: ${(props) => (props.$type === 'success' ? '#ecfdf5' : '#fee2e2')};
  color: ${(props) => (props.$type === 'success' ? '#047857' : '#b91c1c')};
  border: 1px solid ${(props) => (props.$type === 'success' ? '#a7f3d0' : '#fecaca')};
  animation: fadeIn 0.2s ease-out;

  @keyframes fadeIn {
    from {
      opacity: 0;
      transform: translateY(-4px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
`;

const DismissButton = styled.button`
  background: transparent;
  border: none;
  font-size: 16px;
  font-weight: 700;
  color: inherit;
  cursor: pointer;
  line-height: 1;
  padding: 2px 6px;
  border-radius: ${theme.radii.sm};
  opacity: 0.7;

  &:hover {
    opacity: 1;
  }
`;

// Sections
const SectionWrapper = styled.section`
  margin-bottom: 36px;
`;

const SectionHeader = styled.div`
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
`;

const SectionTitle = styled.h2`
  font-size: 18px;
  font-weight: 700;
  color: ${theme.colors.text};
  display: flex;
  align-items: center;
  gap: 8px;
`;

const CountBadge = styled.span<{ $variant?: 'primary' | 'muted' }>`
  font-size: 12px;
  font-weight: 700;
  padding: 2px 10px;
  border-radius: ${theme.radii.full};
  background-color: ${(props) =>
    props.$variant === 'muted' ? '#f1f5f9' : theme.colors.primaryLight};
  color: ${(props) =>
    props.$variant === 'muted' ? theme.colors.textMuted : theme.colors.primary};
`;

// Categories Grid (2 columns on desktop, 1 on mobile)
const CategoriesGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;

  @media (max-width: 768px) {
    grid-template-columns: 1fr;
  }
`;

// Category Card (2-column information layout)
const CategoryCard = styled.div<{ $isDeleted?: boolean; $isInactive?: boolean }>`
  background-color: ${(props) => (props.$isDeleted ? '#f8fafc' : '#ffffff')};
  border-radius: ${theme.radii.lg};
  border: 1px ${(props) => (props.$isDeleted ? 'dashed #cbd5e1' : `solid ${theme.colors.borderLight}`)};
  padding: 20px;
  box-shadow: ${(props) => (props.$isDeleted ? 'none' : theme.shadows.sm)};
  display: flex;
  flex-direction: column;
  gap: 14px;
  opacity: ${(props) => (props.$isDeleted ? 0.85 : props.$isInactive ? 0.75 : 1)};
  transition: ${theme.transitions.default};
`;

const CardTopRow = styled.div`
  display: flex;
  align-items: flex-start;
  gap: 16px;
`;

const CategoryImage = styled.img<{ $isDeleted?: boolean }>`
  width: 76px;
  height: 76px;
  border-radius: ${theme.radii.md};
  object-fit: cover;
  flex-shrink: 0;
  border: 1px solid ${theme.colors.borderLight};
  background-color: #f1f5f9;
  ${(props) => props.$isDeleted && 'filter: grayscale(40%); opacity: 0.85;'}
`;

const CategoryInfo = styled.div`
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
  gap: 4px;
`;

const CategoryName = styled.h3`
  font-size: 16px;
  font-weight: 700;
  color: ${theme.colors.text};
  margin: 0;
  word-break: break-word;
`;

const StatusPill = styled.span<{ $type: 'active' | 'inactive' | 'deleted' }>`
  font-size: 11px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: ${theme.radii.full};
  display: inline-flex;
  align-items: center;
  gap: 4px;
  align-self: flex-start;
  margin-top: 2px;
  margin-bottom: 4px;

  ${(props) =>
    props.$type === 'active' &&
    `
      background-color: #dcfce7;
      color: #166534;
    `}
  ${(props) =>
    props.$type === 'inactive' &&
    `
      background-color: #f1f5f9;
      color: #64748b;
    `}
  ${(props) =>
    props.$type === 'deleted' &&
    `
      background-color: #fee2e2;
      color: #b91c1c;
    `}
`;

const CategoryDescription = styled.p`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  line-height: 1.45;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word;
  margin: 0;
`;

const CardFooter = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 14px;
  border-top: 1px solid ${theme.colors.borderLight};
  margin-top: auto;
  gap: 12px;
`;

const DisplayOrder = styled.span`
  font-size: 12px;
  font-weight: 600;
  color: ${theme.colors.textMuted};
`;

const ActionButtonGroup = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
`;

const EmptySectionBox = styled.div`
  text-align: center;
  padding: 36px 20px;
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px dashed ${theme.colors.border};
  color: ${theme.colors.textMuted};
  font-size: 14px;
`;

// Form components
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

const FormTextarea = styled.textarea`
  padding: 10px 14px;
  border-radius: ${theme.radii.md};
  border: 1px solid ${theme.colors.border};
  font-size: 13px;
  outline: none;
  min-height: 68px;
`;

const CheckboxLabel = styled.label`
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
`;

// Helper: check if a category is soft-deleted
const isCategoryDeleted = (cat: FoodCategoryResponse): boolean => {
  return Boolean(cat.isDeleted || (cat as { is_deleted?: boolean }).is_deleted);
};

export const AdminCategoriesPage: FC = () => {
  const [categories, setCategories] = useState<FoodCategoryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  // Search state
  const [searchQuery, setSearchQuery] = useState('');

  // Create / Edit Modal state
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState<FoodCategoryResponse | null>(null);
  const [modalError, setModalError] = useState<string | null>(null);

  // Form fields
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');
  const [imageUrl, setImageUrl] = useState('');
  const [displayOrder, setDisplayOrder] = useState<number>(1);
  const [isActive, setIsActive] = useState(true);
  const [saving, setSaving] = useState(false);

  // Delete Confirmation Dialog state
  const [categoryToDelete, setCategoryToDelete] = useState<FoodCategoryResponse | null>(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [deleteDialogError, setDeleteDialogError] = useState<string | null>(null);

  const fetchCategories = async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await adminApi.getAllAdminFoodCategories();
      const backendList = res.data || [];

      // Preserve any soft-deleted categories from state in case backend GET endpoint
      // only returns non-deleted records
      setCategories((prev) => {
        if (prev.length === 0) return backendList;
        const backendGuids = new Set(backendList.map((c) => c.categoryGuid));
        const retainedDeleted = prev.filter(
          (c) => isCategoryDeleted(c) && !backendGuids.has(c.categoryGuid)
        );
        return [...backendList, ...retainedDeleted];
      });
    } catch (err: unknown) {
      console.error('Failed to load global food categories:', err);
      const errMsg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Failed to load global food categories.';
      setError(errMsg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCategories();
  }, []);

  // Auto-dismiss success notification after 5 seconds
  useEffect(() => {
    if (successMessage) {
      const timer = setTimeout(() => {
        setSuccessMessage(null);
      }, 5000);
      return () => clearTimeout(timer);
    }
  }, [successMessage]);

  const openAddModal = () => {
    setEditingCategory(null);
    setName('');
    setDescription('');
    setImageUrl('');
    setDisplayOrder(categories.length + 1);
    setIsActive(true);
    setModalError(null);
    setIsModalOpen(true);
  };

  const openEditModal = (cat: FoodCategoryResponse) => {
    setEditingCategory(cat);
    setName(cat.name);
    setDescription(cat.description || '');
    setImageUrl(cat.imageUrl || '');
    setDisplayOrder(cat.displayOrder || 1);
    setIsActive(cat.isActive);
    setModalError(null);
    setIsModalOpen(true);
  };

  const handleSave = async (e: FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;

    try {
      setSaving(true);
      setModalError(null);
      if (editingCategory) {
        await adminApi.updateAdminFoodCategory(editingCategory.categoryGuid, {
          name: name.trim(),
          description: description.trim(),
          imageUrl: imageUrl.trim(),
          displayOrder: Number(displayOrder),
          isActive,
        });
        setSuccessMessage(`Food category "${name.trim()}" updated successfully.`);
      } else {
        await adminApi.createAdminFoodCategory({
          name: name.trim(),
          description: description.trim(),
          imageUrl: imageUrl.trim(),
          displayOrder: Number(displayOrder),
        });
        setSuccessMessage(`Food category "${name.trim()}" created successfully.`);
      }
      setIsModalOpen(false);
      await fetchCategories();
    } catch (err: unknown) {
      console.error('Failed to save category:', err);
      const errMsg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Failed to save food category.';
      setModalError(errMsg);
    } finally {
      setSaving(false);
    }
  };

  // Open delete confirmation modal
  const openDeleteModal = (cat: FoodCategoryResponse) => {
    setCategoryToDelete(cat);
    setDeleteDialogError(null);
  };

  // Close delete confirmation modal
  const closeDeleteModal = () => {
    if (isDeleting) return;
    setCategoryToDelete(null);
    setDeleteDialogError(null);
  };

  // Confirm delete handler
  const handleConfirmDelete = async () => {
    if (!categoryToDelete) return;

    try {
      setIsDeleting(true);
      setDeleteDialogError(null);

      // Call backend soft-delete endpoint
      await adminApi.deleteAdminFoodCategory(categoryToDelete.categoryGuid);

      // Move category to deleted categories in state
      setCategories((prev) =>
        prev.map((c) =>
          c.categoryGuid === categoryToDelete.categoryGuid ? { ...c, isDeleted: true } : c
        )
      );

      setSuccessMessage(`Food category "${categoryToDelete.name}" deleted successfully.`);
      setCategoryToDelete(null);

      // Synchronize with backend
      try {
        const res = await adminApi.getAllAdminFoodCategories();
        const backendList = res.data || [];
        setCategories((prev) => {
          const backendGuids = new Set(backendList.map((c) => c.categoryGuid));
          const retainedDeleted = prev.filter(
            (c) => isCategoryDeleted(c) && !backendGuids.has(c.categoryGuid)
          );
          return [...backendList, ...retainedDeleted];
        });
      } catch (refreshErr) {
        console.warn('Background sync after delete:', refreshErr);
      }
    } catch (err: unknown) {
      console.error('Failed to delete category:', err);
      const errMsg =
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
        'Failed to delete global food category.';
      setDeleteDialogError(errMsg);
    } finally {
      setIsDeleting(false);
    }
  };

  // Filtering: active vs deleted categories
  const activeCategories = categories.filter((c) => !isCategoryDeleted(c));
  const deletedCategories = categories.filter((c) => isCategoryDeleted(c));

  // Search filter
  const trimmedSearch = searchQuery.trim().toLowerCase();
  const matchesSearch = (cat: FoodCategoryResponse): boolean => {
    if (!trimmedSearch) return true;
    const nameMatch = cat.name.toLowerCase().includes(trimmedSearch);
    const descMatch = (cat.description || '').toLowerCase().includes(trimmedSearch);
    return nameMatch || descMatch;
  };

  const filteredActiveCategories = activeCategories.filter(matchesSearch);
  const filteredDeletedCategories = deletedCategories.filter(matchesSearch);

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Global Food Categories</Title>
          <Subtitle>
            Manage system-wide dish classifications and cuisine categories
          </Subtitle>
        </div>

        <Button size="md" onClick={openAddModal}>
          + Create Food Category
        </Button>
      </PageHeader>

      {/* Search Bar */}
      <SearchBarWrapper>
        <SearchInputContainer>
          <SearchIcon>🔍</SearchIcon>
          <SearchInput
            type="text"
            placeholder="Search food categories..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
          {searchQuery && (
            <ClearSearchButton
              type="button"
              onClick={() => setSearchQuery('')}
              title="Clear search"
            >
              ✕
            </ClearSearchButton>
          )}
        </SearchInputContainer>
      </SearchBarWrapper>

      {/* Global Success Banner */}
      {successMessage && (
        <NotificationBanner $type="success">
          <span>✓ {successMessage}</span>
          <DismissButton onClick={() => setSuccessMessage(null)}>✕</DismissButton>
        </NotificationBanner>
      )}

      {/* Global Error Banner */}
      {error && (
        <NotificationBanner $type="error">
          <span>⚠️ {error}</span>
          <DismissButton onClick={() => setError(null)}>✕</DismissButton>
        </NotificationBanner>
      )}

      {loading ? (
        <div style={{ textAlign: 'center', padding: '60px', color: theme.colors.textMuted }}>
          Loading food categories...
        </div>
      ) : (
        <>
          {/* Active Categories Section */}
          <SectionWrapper>
            <SectionHeader>
              <SectionTitle>
                Active Categories
                <CountBadge>{filteredActiveCategories.length}</CountBadge>
              </SectionTitle>
            </SectionHeader>

            {filteredActiveCategories.length === 0 ? (
              <EmptySectionBox>
                {trimmedSearch
                  ? `No active categories found matching "${searchQuery.trim()}".`
                  : 'No active categories found.'}
              </EmptySectionBox>
            ) : (
              <CategoriesGrid>
                {filteredActiveCategories.map((cat) => (
                  <CategoryCard key={cat.categoryGuid} $isInactive={!cat.isActive}>
                    <CardTopRow>
                      <CategoryImage
                        src={cat.imageUrl || DEFAULT_CATEGORY_IMAGE}
                        alt={cat.name}
                        onError={(e) => {
                          (e.currentTarget as HTMLImageElement).src = DEFAULT_CATEGORY_IMAGE;
                        }}
                      />
                      <CategoryInfo>
                        <CategoryName>{cat.name}</CategoryName>
                        <StatusPill $type={cat.isActive ? 'active' : 'inactive'}>
                          ● {cat.isActive ? 'Active' : 'Inactive'}
                        </StatusPill>
                        <CategoryDescription>
                          {cat.description || 'No description provided.'}
                        </CategoryDescription>
                      </CategoryInfo>
                    </CardTopRow>

                    <CardFooter>
                      <DisplayOrder>Order: #{cat.displayOrder || 1}</DisplayOrder>

                      <ActionButtonGroup>
                        <Button
                          variant="outline"
                          size="sm"
                          type="button"
                          onClick={() => openEditModal(cat)}
                        >
                          Edit
                        </Button>
                        <Button
                          variant="danger"
                          size="sm"
                          type="button"
                          onClick={() => openDeleteModal(cat)}
                        >
                          Delete
                        </Button>
                      </ActionButtonGroup>
                    </CardFooter>
                  </CategoryCard>
                ))}
              </CategoriesGrid>
            )}
          </SectionWrapper>

          {/* Deleted Categories Section */}
          <SectionWrapper>
            <SectionHeader>
              <SectionTitle>
                Deleted Categories
                <CountBadge $variant="muted">
                  {filteredDeletedCategories.length}
                </CountBadge>
              </SectionTitle>
            </SectionHeader>

            {filteredDeletedCategories.length === 0 ? (
              <EmptySectionBox>
                {trimmedSearch
                  ? `No deleted categories found matching "${searchQuery.trim()}".`
                  : 'No deleted categories found.'}
              </EmptySectionBox>
            ) : (
              <CategoriesGrid>
                {filteredDeletedCategories.map((cat) => (
                  <CategoryCard key={cat.categoryGuid} $isDeleted>
                    <CardTopRow>
                      <CategoryImage
                        $isDeleted
                        src={cat.imageUrl || DEFAULT_CATEGORY_IMAGE}
                        alt={cat.name}
                        onError={(e) => {
                          (e.currentTarget as HTMLImageElement).src = DEFAULT_CATEGORY_IMAGE;
                        }}
                      />
                      <CategoryInfo>
                        <CategoryName>{cat.name}</CategoryName>
                        <StatusPill $type="deleted">
                          ● Deleted
                        </StatusPill>
                        <CategoryDescription>
                          {cat.description || 'No description provided.'}
                        </CategoryDescription>
                      </CategoryInfo>
                    </CardTopRow>

                    <CardFooter>
                      <DisplayOrder>Order: #{cat.displayOrder || 1}</DisplayOrder>

                      {/* No Edit or Restore button for deleted categories because backend does not support restoration */}
                      <span
                        style={{
                          fontSize: '12px',
                          color: theme.colors.textMuted,
                          fontStyle: 'italic',
                        }}
                      >
                        Soft-deleted
                      </span>
                    </CardFooter>
                  </CategoryCard>
                ))}
              </CategoriesGrid>
            )}
          </SectionWrapper>
        </>
      )}

      {/* Delete Confirmation Modal */}
      <Modal
        isOpen={Boolean(categoryToDelete)}
        onClose={closeDeleteModal}
        title="Delete Food Category?"
        maxWidth="480px"
      >
        <div>
          <p
            style={{
              fontSize: '14px',
              color: theme.colors.text,
              lineHeight: 1.6,
              marginBottom: '20px',
            }}
          >
            Are you sure you want to delete "{categoryToDelete?.name}"? This category will
            be moved to Deleted Categories. It will no longer be available for normal category
            browsing.
          </p>

          {deleteDialogError && (
            <div
              style={{
                padding: '10px 14px',
                backgroundColor: '#fee2e2',
                color: '#b91c1c',
                borderRadius: theme.radii.md,
                fontSize: '13px',
                marginBottom: '20px',
                lineHeight: 1.5,
                border: '1px solid #fecaca',
              }}
            >
              ⚠️ {deleteDialogError}
            </div>
          )}

          <div
            style={{
              display: 'flex',
              gap: '10px',
              justifyContent: 'flex-end',
            }}
          >
            <Button
              variant="ghost"
              type="button"
              onClick={closeDeleteModal}
              disabled={isDeleting}
            >
              Cancel
            </Button>
            <Button
              variant="danger"
              type="button"
              onClick={handleConfirmDelete}
              disabled={isDeleting}
            >
              {isDeleting ? 'Deleting...' : 'Delete Category'}
            </Button>
          </div>
        </div>
      </Modal>

      {/* Add / Edit Category Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingCategory ? 'Edit Global Category' : 'Create Global Food Category'}
      >
        <form onSubmit={handleSave}>
          {modalError && (
            <div
              style={{
                padding: '10px 14px',
                backgroundColor: '#fee2e2',
                color: '#b91c1c',
                borderRadius: theme.radii.md,
                fontSize: '13px',
                marginBottom: '16px',
                lineHeight: 1.5,
                border: '1px solid #fecaca',
              }}
            >
              ⚠️ {modalError}
            </div>
          )}

          <FormGroup>
            <FormLabel>Category Name</FormLabel>
            <FormInput
              type="text"
              required
              placeholder="e.g. Biryani, South Indian, Desserts..."
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </FormGroup>

          <FormGroup>
            <FormLabel>Display Order</FormLabel>
            <FormInput
              type="number"
              required
              min={1}
              value={displayOrder}
              onChange={(e) => setDisplayOrder(Number(e.target.value))}
            />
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
            <FormLabel>Description</FormLabel>
            <FormTextarea
              placeholder="Category description..."
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </FormGroup>

          {editingCategory && (
            <FormGroup>
              <CheckboxLabel>
                <input
                  type="checkbox"
                  checked={isActive}
                  onChange={(e) => setIsActive(e.target.checked)}
                />
                <span>Active (Visible to restaurants)</span>
              </CheckboxLabel>
            </FormGroup>
          )}

          <div
            style={{
              marginTop: '20px',
              display: 'flex',
              gap: '10px',
              justifyContent: 'flex-end',
            }}
          >
            <Button
              variant="ghost"
              type="button"
              onClick={() => setIsModalOpen(false)}
              disabled={saving}
            >
              Cancel
            </Button>
            <Button variant="primary" type="submit" disabled={saving}>
              {saving ? 'Saving...' : editingCategory ? 'Save Changes' : 'Create Category'}
            </Button>
          </div>
        </form>
      </Modal>
    </PageContainer>
  );
};
