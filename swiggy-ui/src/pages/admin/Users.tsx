import { getUsers, blockUser, unblockUser } from "../../api/adminApi";

import type { AdminUser } from "../../types/admin";

import type { Column } from "../../components/common/DataTable";
import AccountManagement from "../../components/admin/AccountManagement";

export default function Users() {
  const columns: Column<AdminUser>[] = [
    {
      header: "ID",
      render: (row) => row.userId,
    },
    {
      header: "Name",
      render: (row) => row.name || "-",
    },
    {
      header: "Email",
      render: (row) => row.email || "-",
    },
    {
      header: "Phone",
      render: (row) => row.phone,
    },
    {
      header: "Phone Verified",
      render: (row) => (row.phoneVerified ? "Yes" : "No"),
    },
    {
      header: "Created At",
      render: (row) => new Date(row.createdAt).toLocaleDateString("en-IN"),
    },
  ];

  return (
    <AccountManagement<AdminUser>
      title="Users"
      columns={columns}
      getRowId={(row) => row.userId}
      fetchAccounts={getUsers}
      blockAccount={blockUser}
      unblockAccount={unblockUser}
    />
  );
}
