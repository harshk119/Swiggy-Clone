import { useEffect, useMemo, useState } from "react";

import {
  Alert,
  Box,
  Button,
  Chip,
  CircularProgress,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  FormControlLabel,
  MenuItem as SelectMenuItem,
  Paper,
  Snackbar,
  Stack,
  Switch,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
} from "@mui/material";

import { Link as RouterLink } from "react-router-dom";

import type {
  Category,
  MenuItem as MenuItemType,
  MenuItemForm,
} from "../../types/owner";

interface MenuManagerProps {
  fetchItems: () => Promise<MenuItemType[]>;
  fetchCategories: () => Promise<Category[]>;
  createItem: (data: MenuItemForm) => Promise<unknown>;
  updateItem: (id: number, data: MenuItemForm) => Promise<unknown>;
  toggleAvailability: (id: number, available: boolean) => Promise<unknown>;
}

interface FormValues {
  categoryId: string;
  name: string;
  description: string;
  price: string;
  imageUrl: string;
  vegetarian: boolean;
}

const initialForm: FormValues = {
  categoryId: "",
  name: "",
  description: "",
  price: "",
  imageUrl: "",
  vegetarian: true,
};

export default function MenuManager({
  fetchItems,
  fetchCategories,
  createItem,
  updateItem,
  toggleAvailability,
}: MenuManagerProps) {
  const [items, setItems] = useState<MenuItemType[]>([]);
  const [categories, setCategories] = useState<Category[]>([]);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const [search, setSearch] = useState("");
  const [selectedCategory, setSelectedCategory] = useState("");

  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<MenuItemType | null>(null);
  const [form, setForm] = useState<FormValues>(initialForm);

  const [error, setError] = useState("");
  const [restaurantRequired, setRestaurantRequired] = useState(false);

  const [notification, setNotification] = useState<{
    message: string;
    severity: "success" | "error";
  } | null>(null);

  const [updatingIds, setUpdatingIds] = useState<number[]>([]);

  async function loadData() {
    setLoading(true);
    setError("");
    setRestaurantRequired(false);

    try {
      const [menuItems, menuCategories] = await Promise.all([
        fetchItems(),
        fetchCategories(),
      ]);

      setItems(menuItems);
      setCategories(menuCategories);
    } catch (err) {
      const message =
        err instanceof Error ? err.message : "Unable to load menu";

      setError(message);

      if (message.toLowerCase().includes("create your restaurant first")) {
        setRestaurantRequired(true);
      }
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    void loadData();
    // Load data when the component mounts.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  function handleFormChange(field: keyof FormValues, value: string | boolean) {
    setForm((previous) => ({
      ...previous,
      [field]: value,
    }));
  }

  function handleAdd() {
    setEditingItem(null);
    setForm(initialForm);
    setError("");
    setDialogOpen(true);
  }

  function handleEdit(item: MenuItemType) {
    setEditingItem(item);

    setForm({
      categoryId: String(item.categoryId),
      name: item.name,
      description: item.description ?? "",
      price: String(item.price),
      imageUrl: item.imageUrl ?? "",
      vegetarian: item.vegetarian,
    });

    setError("");
    setDialogOpen(true);
  }

  function handleCloseDialog() {
    if (saving) return;

    setDialogOpen(false);
    setEditingItem(null);
    setForm(initialForm);
  }

  const price = Number(form.price);

  const isFormValid =
    form.name.trim().length > 0 &&
    form.categoryId !== "" &&
    Number.isFinite(price) &&
    price >= 0.01;

  async function handleSubmit() {
    if (!isFormValid) return;

    const payload: MenuItemForm = {
      categoryId: Number(form.categoryId),
      name: form.name.trim(),
      description: form.description.trim() || null,
      price,
      imageUrl: form.imageUrl.trim() || null,
      vegetarian: form.vegetarian,
    };

    setSaving(true);
    setError("");

    try {
      if (editingItem) {
        await updateItem(editingItem.menuItemId, payload);
      } else {
        await createItem(payload);
      }

      setDialogOpen(false);
      setEditingItem(null);
      setForm(initialForm);

      await loadData();

      setNotification({
        message: editingItem
          ? "Menu item updated successfully."
          : "Menu item created successfully.",
        severity: "success",
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to save menu item");
    } finally {
      setSaving(false);
    }
  }

  async function handleAvailabilityChange(
    item: MenuItemType,
    available: boolean,
  ) {
    const previousItems = items;

    // Update the row immediately.
    setItems((current) =>
      current.map((row) =>
        row.menuItemId === item.menuItemId ? { ...row, available } : row,
      ),
    );

    setUpdatingIds((current) => [...current, item.menuItemId]);

    try {
      await toggleAvailability(item.menuItemId, available);

      setNotification({
        message: `Menu item marked ${available ? "available" : "unavailable"}.`,
        severity: "success",
      });
    } catch (err) {
      // Roll back if the API request fails.
      setItems(previousItems);

      setNotification({
        message:
          err instanceof Error
            ? err.message
            : "Unable to update item availability.",
        severity: "error",
      });
    } finally {
      setUpdatingIds((current) =>
        current.filter((id) => id !== item.menuItemId),
      );
    }
  }

  const filteredItems = useMemo(() => {
    return items.filter((item) => {
      const matchesName = item.name
        .toLowerCase()
        .includes(search.toLowerCase());

      const matchesCategory =
        selectedCategory === "" || String(item.categoryId) === selectedCategory;

      return matchesName && matchesCategory;
    });
  }, [items, search, selectedCategory]);

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" mt={6}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <Box>
      <Stack
        direction={{ xs: "column", sm: "row" }}
        justifyContent="space-between"
        alignItems={{ xs: "stretch", sm: "center" }}
        spacing={2}
        mb={3}
      >
        <Box>
          <Typography variant="h4" fontWeight={700}>
            Menu Management
          </Typography>

          <Typography color="text.secondary" mt={0.5}>
            Add and manage your restaurant menu items.
          </Typography>
        </Box>

        {!restaurantRequired && (
          <Button variant="contained" onClick={handleAdd}>
            Add Menu Item
          </Button>
        )}
      </Stack>

      {error && (
        <Alert
          severity="error"
          sx={{ mb: 3 }}
          action={
            restaurantRequired ? (
              <Button
                color="inherit"
                component={RouterLink}
                to="/owner/restaurant"
              >
                Go to Restaurant
              </Button>
            ) : (
              <Button color="inherit" onClick={() => void loadData()}>
                Retry
              </Button>
            )
          }
        >
          {error}
          {restaurantRequired &&
            " Please register your restaurant before managing its menu."}
        </Alert>
      )}

      {!restaurantRequired && (
        <>
          <Stack direction={{ xs: "column", sm: "row" }} spacing={2} mb={3}>
            <TextField
              label="Search menu items"
              size="small"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              fullWidth
            />

            <TextField
              select
              label="Category"
              size="small"
              value={selectedCategory}
              onChange={(event) => setSelectedCategory(event.target.value)}
              sx={{ minWidth: { sm: 200 } }}
            >
              <SelectMenuItem value="">All Categories</SelectMenuItem>

              {categories.map((category) => (
                <SelectMenuItem
                  key={category.categoryId}
                  value={String(category.categoryId)}
                >
                  {category.categoryName}
                </SelectMenuItem>
              ))}
            </TextField>
          </Stack>

          <TableContainer component={Paper} sx={{ borderRadius: 2 }}>
            <Table>
              <TableHead>
                <TableRow>
                  <TableCell>
                    <strong>Name</strong>
                  </TableCell>

                  <TableCell>
                    <strong>Category</strong>
                  </TableCell>

                  <TableCell>
                    <strong>Price</strong>
                  </TableCell>

                  <TableCell>
                    <strong>Type</strong>
                  </TableCell>

                  <TableCell>
                    <strong>Available</strong>
                  </TableCell>

                  <TableCell align="center">
                    <strong>Action</strong>
                  </TableCell>
                </TableRow>
              </TableHead>

              <TableBody>
                {filteredItems.map((item) => (
                  <TableRow key={item.menuItemId} hover>
                    <TableCell>
                      <Typography fontWeight={600}>{item.name}</Typography>

                      {item.description && (
                        <Typography variant="caption" color="text.secondary">
                          {item.description}
                        </Typography>
                      )}
                    </TableCell>

                    <TableCell>{item.categoryName}</TableCell>

                    <TableCell>₹{item.price.toFixed(2)}</TableCell>

                    <TableCell>
                      <Chip
                        size="small"
                        label={item.vegetarian ? "Veg" : "Non-Veg"}
                        color={item.vegetarian ? "success" : "error"}
                        variant="outlined"
                      />
                    </TableCell>

                    <TableCell>
                      <Switch
                        checked={item.available}
                        disabled={updatingIds.includes(item.menuItemId)}
                        onChange={(event) =>
                          void handleAvailabilityChange(
                            item,
                            event.target.checked,
                          )
                        }
                      />
                    </TableCell>

                    <TableCell align="center">
                      <Button
                        size="small"
                        variant="outlined"
                        onClick={() => handleEdit(item)}
                      >
                        Edit
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}

                {filteredItems.length === 0 && (
                  <TableRow>
                    <TableCell colSpan={6} align="center">
                      <Typography color="text.secondary" py={3}>
                        {items.length === 0
                          ? "No menu items added yet."
                          : "No matching menu items found."}
                      </Typography>
                    </TableCell>
                  </TableRow>
                )}
              </TableBody>
            </Table>
          </TableContainer>
        </>
      )}

      {/* Add/Edit dialog */}
      <Dialog
        open={dialogOpen}
        onClose={handleCloseDialog}
        fullWidth
        maxWidth="sm"
      >
        <DialogTitle>
          {editingItem ? "Edit Menu Item" : "Add Menu Item"}
        </DialogTitle>

        <DialogContent>
          <Stack spacing={2} mt={1}>
            <TextField
              select
              label="Category"
              value={form.categoryId}
              onChange={(event) =>
                handleFormChange("categoryId", event.target.value)
              }
              required
              fullWidth
            >
              {categories.map((category) => (
                <SelectMenuItem
                  key={category.categoryId}
                  value={String(category.categoryId)}
                >
                  {category.categoryName}
                </SelectMenuItem>
              ))}
            </TextField>

            <TextField
              label="Item Name"
              value={form.name}
              onChange={(event) => handleFormChange("name", event.target.value)}
              required
              fullWidth
            />

            <TextField
              label="Description"
              value={form.description}
              onChange={(event) =>
                handleFormChange("description", event.target.value)
              }
              multiline
              minRows={2}
              fullWidth
            />

            <TextField
              label="Price (₹)"
              type="number"
              value={form.price}
              onChange={(event) =>
                handleFormChange("price", event.target.value)
              }
              inputProps={{ min: 0.01, step: "0.01" }}
              required
              fullWidth
            />

            <TextField
              label="Image URL (optional)"
              type="url"
              value={form.imageUrl}
              onChange={(event) =>
                handleFormChange("imageUrl", event.target.value)
              }
              fullWidth
            />

            <FormControlLabel
              control={
                <Switch
                  checked={form.vegetarian}
                  onChange={(event) =>
                    handleFormChange("vegetarian", event.target.checked)
                  }
                />
              }
              label={form.vegetarian ? "Vegetarian" : "Non-Vegetarian"}
            />

            {error && !restaurantRequired && (
              <Alert severity="error">{error}</Alert>
            )}
          </Stack>
        </DialogContent>

        <DialogActions sx={{ px: 3, pb: 2 }}>
          <Button onClick={handleCloseDialog} disabled={saving}>
            Cancel
          </Button>

          <Button
            variant="contained"
            onClick={() => void handleSubmit()}
            disabled={!isFormValid || saving}
          >
            {saving ? (
              <CircularProgress size={22} color="inherit" />
            ) : editingItem ? (
              "Save Changes"
            ) : (
              "Add Item"
            )}
          </Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={notification !== null}
        autoHideDuration={3500}
        onClose={() => setNotification(null)}
        anchorOrigin={{ vertical: "bottom", horizontal: "right" }}
      >
        <Alert
          severity={notification?.severity ?? "success"}
          variant="filled"
          onClose={() => setNotification(null)}
        >
          {notification?.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
