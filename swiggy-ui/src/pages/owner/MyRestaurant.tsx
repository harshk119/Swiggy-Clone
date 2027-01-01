import { useCallback, useEffect, useState } from "react";
import type { FormEvent } from "react";

import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  CardMedia,
  CircularProgress,
  Divider,
  FormControlLabel,
  Paper,
  Snackbar,
  Switch,
  TextField,
  Typography,
} from "@mui/material";

import {
  createRestaurant,
  getMyRestaurant,
  setRestaurantOpen,
  updateRestaurant,
} from "../../api/ownerApi";

import type { OwnerRestaurant, RestaurantForm } from "../../types/owner";

interface FormValues {
  name: string;
  description: string;
  fssaiLicense: string;
  avgPrepTimeMins: string;
  costForTwo: string;
  imageUrl: string;
  cuisine: string;
  street: string;
  city: string;
  state: string;
  pincode: string;
}

const initialForm: FormValues = {
  name: "",
  description: "",
  fssaiLicense: "",
  avgPrepTimeMins: "",
  costForTwo: "",
  imageUrl: "",
  cuisine: "",
  street: "",
  city: "",
  state: "",
  pincode: "",
};

export default function MyRestaurant() {
  const [restaurant, setRestaurant] = useState<OwnerRestaurant | null>(null);
  const [form, setForm] = useState<FormValues>(initialForm);

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [updatingOpen, setUpdatingOpen] = useState(false);

  const [isEditing, setIsEditing] = useState(false);

  const [error, setError] = useState("");
  const [snackbarOpen, setSnackbarOpen] = useState(false);

  const loadRestaurant = useCallback(async () => {
    setLoading(true);
    setError("");

    try {
      const data = await getMyRestaurant();

      setRestaurant(data);

      if (data) {
        setForm({
          name: data.name ?? "",
          description: data.description ?? "",
          fssaiLicense: data.fssaiLicense ?? "",
          avgPrepTimeMins: String(data.avgPrepTimeMins ?? ""),
          costForTwo: String(data.costForTwo ?? ""),
          imageUrl: data.imageUrl ?? "",
          cuisine: data.cuisine ?? "",
          street: data.street ?? "",
          city: data.city ?? "",
          state: data.state ?? "",
          pincode: data.pincode ?? "",
        });
      } else {
        setForm(initialForm);
      }
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to load restaurant details",
      );
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadRestaurant();
  }, [loadRestaurant]);

  function handleChange(field: keyof FormValues, value: string) {
    setForm((previous) => ({
      ...previous,
      [field]: value,
    }));
  }

  function handleAddRestaurant() {
    setForm(initialForm);
    setError("");
    setIsEditing(true);
  }

  function handleEditRestaurant() {
    setError("");
    setIsEditing(true);
  }

  function handleCancel() {
    setError("");
    setIsEditing(false);

    if (restaurant) {
      setForm({
        name: restaurant.name ?? "",
        description: restaurant.description ?? "",
        fssaiLicense: restaurant.fssaiLicense ?? "",
        avgPrepTimeMins: String(restaurant.avgPrepTimeMins ?? ""),
        costForTwo: String(restaurant.costForTwo ?? ""),
        imageUrl: restaurant.imageUrl ?? "",
        cuisine: restaurant.cuisine ?? "",
        street: restaurant.street ?? "",
        city: restaurant.city ?? "",
        state: restaurant.state ?? "",
        pincode: restaurant.pincode ?? "",
      });
    } else {
      setForm(initialForm);
    }
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");

    if (!/^\d{14}$/.test(form.fssaiLicense)) {
      setError("FSSAI license must contain exactly 14 digits.");
      return;
    }

    const prepTime = Number(form.avgPrepTimeMins);

    if (!Number.isInteger(prepTime) || prepTime < 1) {
      setError("Preparation time must be at least 1 minute.");
      return;
    }

    const cost = Number(form.costForTwo);

    if (!Number.isFinite(cost) || cost < 0) {
      setError("Cost for two must be a valid non-negative number.");
      return;
    }

    if (!/^[1-9]\d{5}$/.test(form.pincode)) {
      setError("Pincode must contain 6 digits and cannot start with 0.");
      return;
    }

    const payload: RestaurantForm = {
      name: form.name.trim(),
      description: form.description.trim() || null,
      fssaiLicense: form.fssaiLicense,
      avgPrepTimeMins: prepTime,
      costForTwo: cost,
      imageUrl: form.imageUrl.trim() || null,
      cuisine: form.cuisine.trim(),
      street: form.street.trim(),
      city: form.city.trim(),
      state: form.state.trim(),
      pincode: form.pincode,
    };

    setSaving(true);

    try {
      if (restaurant) {
        await updateRestaurant(payload);
      } else {
        await createRestaurant(payload);
      }

      await loadRestaurant();

      setIsEditing(false);
      setSnackbarOpen(true);
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to save restaurant",
      );
    } finally {
      setSaving(false);
    }
  }

  async function handleOpenChange(open: boolean) {
    setUpdatingOpen(true);
    setError("");

    try {
      const updated = await setRestaurantOpen(open);
      setRestaurant(updated);
    } catch (err) {
      setError(
        err instanceof Error
          ? err.message
          : "Unable to update restaurant status",
      );
    } finally {
      setUpdatingOpen(false);
    }
  }

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" mt={6}>
        <CircularProgress />
      </Box>
    );
  }

  const blocked = restaurant?.approvalStatus === "BLOCKED";

  return (
    <Box>
      <Typography variant="h4" fontWeight={700} mb={3}>
        My Restaurant
      </Typography>

      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Restaurant exists: show card unless editing */}
      {restaurant && !isEditing && (
        <>
          {restaurant.approvalStatus === "PENDING" && (
            <Alert severity="info" sx={{ mb: 3 }}>
              Your restaurant is waiting for admin approval.
            </Alert>
          )}

          {restaurant.approvalStatus === "APPROVED" && (
            <Alert
              severity="success"
              sx={{ mb: 3 }}
              action={
                <FormControlLabel
                  label={restaurant.open ? "Open" : "Closed"}
                  control={
                    <Switch
                      checked={restaurant.open}
                      disabled={updatingOpen}
                      onChange={(event) =>
                        handleOpenChange(event.target.checked)
                      }
                    />
                  }
                />
              }
            >
              Your restaurant is approved.
            </Alert>
          )}

          {restaurant.approvalStatus === "REJECTED" && (
            <Alert severity="error" sx={{ mb: 3 }}>
              <Typography fontWeight={600}>
                Restaurant application rejected.
              </Typography>
              <Typography>
                Reason: {restaurant.rejectionReason || "No reason provided."}
              </Typography>
              <Typography mt={1}>
                Edit your details and save to resubmit for approval.
              </Typography>
            </Alert>
          )}

          {blocked && (
            <Alert severity="error" sx={{ mb: 3 }}>
              Your restaurant is blocked. You cannot edit its details.
            </Alert>
          )}

          <Card
            sx={{
              borderRadius: 3,
              overflow: "hidden",
              maxWidth: 850,
            }}
          >
            {restaurant.imageUrl && (
              <CardMedia
                component="img"
                image={restaurant.imageUrl}
                alt={restaurant.name}
                sx={{
                  height: { xs: 180, sm: 250 },
                  objectFit: "cover",
                }}
              />
            )}

            <CardContent sx={{ p: { xs: 2, sm: 3 } }}>
              <Box
                display="flex"
                justifyContent="space-between"
                alignItems="flex-start"
                gap={2}
                flexWrap="wrap"
              >
                <Box>
                  <Typography variant="h5" fontWeight={700}>
                    {restaurant.name}
                  </Typography>

                  <Typography color="text.secondary" mt={0.5}>
                    {restaurant.cuisine}
                  </Typography>
                </Box>

                {!blocked && (
                  <Button variant="contained" onClick={handleEditRestaurant}>
                    Edit Details
                  </Button>
                )}
              </Box>

              {restaurant.description && (
                <Typography color="text.secondary" mt={2}>
                  {restaurant.description}
                </Typography>
              )}

              <Divider sx={{ my: 3 }} />

              <Box
                display="grid"
                gridTemplateColumns={{
                  xs: "1fr 1fr",
                  sm: "1fr 1fr 1fr",
                }}
                gap={3}
              >
                <Box>
                  <Typography color="text.secondary" variant="body2">
                    Cost for two
                  </Typography>
                  <Typography fontWeight={600}>
                    ₹{restaurant.costForTwo}
                  </Typography>
                </Box>

                <Box>
                  <Typography color="text.secondary" variant="body2">
                    Preparation time
                  </Typography>
                  <Typography fontWeight={600}>
                    {restaurant.avgPrepTimeMins} minutes
                  </Typography>
                </Box>

                <Box>
                  <Typography color="text.secondary" variant="body2">
                    FSSAI License
                  </Typography>
                  <Typography fontWeight={600}>
                    {restaurant.fssaiLicense}
                  </Typography>
                </Box>
              </Box>

              <Divider sx={{ my: 3 }} />

              <Typography fontWeight={600} mb={1}>
                Restaurant Address
              </Typography>

              <Typography color="text.secondary">
                {restaurant.street}, {restaurant.city}, {restaurant.state} -{" "}
                {restaurant.pincode}
              </Typography>
            </CardContent>
          </Card>
        </>
      )}

      {/* No restaurant: show empty state */}
      {!restaurant && !isEditing && (
        <Paper
          sx={{
            p: { xs: 3, sm: 5 },
            borderRadius: 3,
            textAlign: "center",
            maxWidth: 700,
            mx: "auto",
            mt: 3,
          }}
        >
          <Box
            sx={{
              width: 72,
              height: 72,
              borderRadius: "50%",
              bgcolor: "action.hover",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              mx: "auto",
              mb: 2,
              fontSize: 36,
            }}
          >
            🏪
          </Box>

          <Typography variant="h5" fontWeight={700}>
            Register Your Restaurant
          </Typography>

          <Typography color="text.secondary" mt={1} mb={3}>
            You haven't registered a restaurant yet. Add your restaurant details
            to get started.
          </Typography>

          <Button
            variant="contained"
            size="large"
            onClick={handleAddRestaurant}
          >
            Add Restaurant
          </Button>
        </Paper>
      )}

      {/* Add or edit form */}
      {isEditing && (
        <Paper
          sx={{
            p: { xs: 2, sm: 3 },
            borderRadius: 3,
          }}
        >
          <Box
            display="flex"
            justifyContent="space-between"
            alignItems="center"
            flexWrap="wrap"
            gap={2}
            mb={1}
          >
            <Typography variant="h6" fontWeight={600}>
              {restaurant
                ? "Edit Restaurant Details"
                : "Create Your Restaurant"}
            </Typography>

            <Button
              variant="outlined"
              color="inherit"
              onClick={handleCancel}
              disabled={saving}
            >
              Cancel
            </Button>
          </Box>

          <Typography color="text.secondary" mb={3}>
            {restaurant
              ? "Update your restaurant information below."
              : "Enter your restaurant information to submit it for admin approval."}
          </Typography>

          <Box component="form" onSubmit={handleSubmit}>
            <Box
              sx={{
                display: "grid",
                gridTemplateColumns: { xs: "1fr", sm: "1fr 1fr" },
                gap: 2,
              }}
            >
              <TextField
                label="Restaurant Name"
                value={form.name}
                onChange={(e) => handleChange("name", e.target.value)}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Cuisine"
                value={form.cuisine}
                onChange={(e) => handleChange("cuisine", e.target.value)}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="FSSAI License Number"
                value={form.fssaiLicense}
                onChange={(e) =>
                  handleChange(
                    "fssaiLicense",
                    e.target.value.replace(/\D/g, "").slice(0, 14),
                  )
                }
                inputProps={{ maxLength: 14, inputMode: "numeric" }}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Preparation Time (minutes)"
                type="number"
                value={form.avgPrepTimeMins}
                onChange={(e) =>
                  handleChange("avgPrepTimeMins", e.target.value)
                }
                inputProps={{ min: 1, step: 1 }}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Cost for Two (₹)"
                type="number"
                value={form.costForTwo}
                onChange={(e) => handleChange("costForTwo", e.target.value)}
                inputProps={{ min: 0, step: "0.01" }}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Image URL (optional)"
                type="url"
                value={form.imageUrl}
                onChange={(e) => handleChange("imageUrl", e.target.value)}
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Street"
                value={form.street}
                onChange={(e) => handleChange("street", e.target.value)}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="City"
                value={form.city}
                onChange={(e) => handleChange("city", e.target.value)}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="State"
                value={form.state}
                onChange={(e) => handleChange("state", e.target.value)}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Pincode"
                value={form.pincode}
                onChange={(e) =>
                  handleChange(
                    "pincode",
                    e.target.value.replace(/\D/g, "").slice(0, 6),
                  )
                }
                inputProps={{ maxLength: 6, inputMode: "numeric" }}
                required
                fullWidth
                disabled={blocked || saving}
              />

              <TextField
                label="Description (optional)"
                value={form.description}
                onChange={(e) => handleChange("description", e.target.value)}
                multiline
                minRows={3}
                fullWidth
                disabled={blocked || saving}
                sx={{ gridColumn: { sm: "1 / -1" } }}
              />
            </Box>

            {!blocked && (
              <Button
                type="submit"
                variant="contained"
                disabled={saving}
                sx={{ mt: 3 }}
              >
                {saving ? (
                  <CircularProgress size={22} color="inherit" />
                ) : restaurant ? (
                  "Save Changes"
                ) : (
                  "Create Restaurant"
                )}
              </Button>
            )}
          </Box>
        </Paper>
      )}

      <Snackbar
        open={snackbarOpen}
        autoHideDuration={3000}
        onClose={() => setSnackbarOpen(false)}
        anchorOrigin={{ vertical: "bottom", horizontal: "center" }}
      >
        <Alert
          severity="success"
          variant="filled"
          onClose={() => setSnackbarOpen(false)}
        >
          Restaurant details saved successfully.
        </Alert>
      </Snackbar>
    </Box>
  );
}
