import { useEffect, useState } from "react";

import {
  Box,
  Typography,
  Stack,
  TextField,
  MenuItem,
  Button,
  Alert,
  Snackbar,
} from "@mui/material";

import DataTable from "../common/DataTable";
import type { Column } from "../common/DataTable";

import StatusChip from "../common/StatusChip";
import ConfirmDialog from "../common/ConfirmDialog";

import useDebounce from "../../hooks/useDebounce";

import type { AccountStatus, PageResponse } from "../../types/admin";

interface Account {
  name: string;
  status: AccountStatus;
}

interface ListParams {
  page: number;
  size: number;
  search: string;
  status?: AccountStatus;
}

interface AccountManagementProps<T extends Account> {
  title: string;
  columns: Column<T>[];
  getRowId: (row: T) => number;

  fetchAccounts: (params: ListParams) => Promise<PageResponse<T>>;

  blockAccount: (id: number) => Promise<unknown>;
  unblockAccount: (id: number) => Promise<unknown>;

  onAdd?: () => void;
  onEdit?: (row: T) => void;
  refreshKey?: number;
}

export default function AccountManagement<T extends Account>({
  title,
  columns,
  getRowId,
  fetchAccounts,
  blockAccount,
  unblockAccount,
  onAdd,
  onEdit,
  refreshKey = 0,
}: AccountManagementProps<T>) {
  const [rows, setRows] = useState<T[]>([]);

  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(10);
  const [totalItems, setTotalItems] = useState(0);

  const [search, setSearch] = useState("");
  const [status, setStatus] = useState<AccountStatus | "">("");

  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [refresh, setRefresh] = useState(0);

  const debouncedSearch = useDebounce(search, 400);

  const [selected, setSelected] = useState<T | null>(null);

  const [actionLoading, setActionLoading] = useState(false);

  const [notification, setNotification] = useState<{
    message: string;
    severity: "success" | "error";
  } | null>(null);

  // Fetch records from the backend
  useEffect(() => {
    let ignore = false;

    async function loadAccounts() {
      setLoading(true);
      setError("");

      try {
        const response = await fetchAccounts({
          page,
          size: pageSize,
          search: debouncedSearch,
          status: status || undefined,
        });

        if (ignore) return;

        if (page > 0 && page >= response.totalPages) {
          setPage(Math.max(0, response.totalPages - 1));
          return;
        }

        setRows(response.items);
        setTotalItems(response.totalItems);
      } catch (err) {
        if (ignore) return;

        setError(err instanceof Error ? err.message : "Failed to load records");

        setRows([]);
        setTotalItems(0);
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    }

    loadAccounts();

    return () => {
      ignore = true;
    };
  }, [
    page,
    pageSize,
    debouncedSearch,
    status,
    refresh,
    refreshKey,
    fetchAccounts,
  ]);

  // Block or unblock account
  async function handleAction() {
    if (!selected) return;

    setActionLoading(true);

    try {
      const id = getRowId(selected);

      if (selected.status === "ACTIVE") {
        await blockAccount(id);
      } else {
        await unblockAccount(id);
      }

      setNotification({
        message: "Account updated successfully",
        severity: "success",
      });

      setSelected(null);
      setRefresh((previous) => previous + 1);
    } catch (err) {
      setNotification({
        message: err instanceof Error ? err.message : "Operation failed",
        severity: "error",
      });
    } finally {
      setActionLoading(false);
    }
  }

  // Add common columns
  const tableColumns: Column<T>[] = [
    ...columns,
    {
      header: "Status",
      render: (row) => <StatusChip status={row.status} />,
    },
    {
      header: "Actions",
      render: (row) => (
        <Stack direction="row" spacing={1}>
          {onEdit && (
            <Button size="small" variant="outlined" onClick={() => onEdit(row)}>
              Edit
            </Button>
          )}

          <Button
            size="small"
            variant="outlined"
            color={row.status === "ACTIVE" ? "error" : "success"}
            onClick={() => setSelected(row)}
          >
            {row.status === "ACTIVE" ? "Block" : "Unblock"}
          </Button>
        </Stack>
      ),
    },
  ];

  const actionLabel = selected?.status === "ACTIVE" ? "Block" : "Unblock";

  return (
    <Box>
      <Stack
        direction="row"
        justifyContent="space-between"
        alignItems="center"
        mb={3}
      >
        <Typography variant="h4" fontWeight={700}>
          {title}
        </Typography>

        {onAdd && (
          <Button variant="contained" onClick={onAdd}>
            Add Partner
          </Button>
        )}
      </Stack>

      {/* Search and filter */}
      <Stack direction={{ xs: "column", sm: "row" }} spacing={2} mb={3}>
        <TextField
          label="Search"
          size="small"
          value={search}
          onChange={(event) => {
            setSearch(event.target.value);
            setPage(0);
          }}
          sx={{
            minWidth: 250,
            backgroundColor: "white",
          }}
        />

        <TextField
          select
          label="Status"
          size="small"
          value={status}
          onChange={(event) => {
            setStatus(event.target.value as AccountStatus | "");
            setPage(0);
          }}
          sx={{
            minWidth: 180,
            backgroundColor: "white",
          }}
        >
          <MenuItem value="">All Statuses</MenuItem>

          <MenuItem value="ACTIVE">Active</MenuItem>

          <MenuItem value="BLOCKED">Blocked</MenuItem>
        </TextField>
      </Stack>

      {/* Error message */}
      {error && (
        <Alert
          severity="error"
          sx={{ mb: 2 }}
          action={
            <Button
              color="inherit"
              onClick={() => setRefresh((previous) => previous + 1)}
            >
              Retry
            </Button>
          }
        >
          {error}
        </Alert>
      )}

      {/* Data table */}
      {!error && (
        <DataTable<T>
          columns={tableColumns}
          rows={rows}
          getRowId={getRowId}
          page={page}
          totalItems={totalItems}
          pageSize={pageSize}
          onPageChange={setPage}
          onPageSizeChange={(size) => {
            setPageSize(size);
            setPage(0);
          }}
          loading={loading}
        />
      )}

      {/* Confirmation dialog */}
      <ConfirmDialog
        open={selected !== null}
        title={`${actionLabel} Account?`}
        message={`Are you sure you want to ${actionLabel.toLowerCase()} ${selected?.name || ""}?`}
        confirmText={actionLabel}
        confirmColor={selected?.status === "ACTIVE" ? "error" : "success"}
        loading={actionLoading}
        onClose={() => setSelected(null)}
        onConfirm={handleAction}
      />

      {/* Notification */}
      <Snackbar
        open={notification !== null}
        autoHideDuration={4000}
        onClose={() => setNotification(null)}
        anchorOrigin={{
          vertical: "bottom",
          horizontal: "right",
        }}
      >
        <Alert
          severity={notification?.severity || "success"}
          variant="filled"
          onClose={() => setNotification(null)}
        >
          {notification?.message}
        </Alert>
      </Snackbar>
    </Box>
  );
}
