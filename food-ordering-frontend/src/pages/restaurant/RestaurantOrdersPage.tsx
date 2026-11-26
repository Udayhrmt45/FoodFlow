import { useState, useEffect, useCallback, type FC } from "react";
import { useNavigate } from "react-router-dom";
import styled from "styled-components";
import { theme } from "../../styles/GlobalStyles";
import type { OrderStatus, Order, RestaurantDashboardSummary } from "../../types";
import {
  OrderStatusBadge,
  VegNonVegBadge,
} from "../../components/common/Badge";
import { Button } from "../../components/common/Button";
import { EmptyState } from "../../components/common/EmptyState";
import { orderApi } from "../../api/orderApi";
import { restaurantDashboardApi } from "../../api/restaurantDashboardApi";
import { mapOrderResponseToOrder } from "../../utils/mappers";

const formatCurrency = (amount: number): string => {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 2,
  }).format(amount);
};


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

const StatsRow = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 28px;
`;

const StatCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
`;

const StatLabel = styled.div`
  font-size: 13px;
  color: ${theme.colors.textMuted};
  font-weight: 600;
  margin-bottom: 6px;
`;

const StatValue = styled.div`
  font-size: 24px;
  font-weight: 800;
  color: ${theme.colors.text};
`;

const SkeletonValue = styled.span`
  display: inline-block;
  width: 70px;
  height: 24px;
  background: linear-gradient(90deg, #f1f5f9 25%, #e2e8f0 50%, #f1f5f9 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: ${theme.radii.sm};

  @keyframes shimmer {
    0% {
      background-position: 200% 0;
    }
    100% {
      background-position: -200% 0;
    }
  }
`;


const FilterTabs = styled.div`
  display: flex;
  gap: 10px;
  overflow-x: auto;
  margin-bottom: 24px;
  padding-bottom: 4px;
`;

const TabPill = styled.button<{ $active: boolean }>`
  padding: 8px 16px;
  font-size: 13px;
  font-weight: 700;
  border-radius: ${theme.radii.full};
  background-color: ${(props) =>
    props.$active ? theme.colors.primary : "#ffffff"};
  color: ${(props) => (props.$active ? "#ffffff" : theme.colors.text)};
  border: 1px solid
    ${(props) => (props.$active ? theme.colors.primary : theme.colors.border)};
  white-space: nowrap;
  transition: ${theme.transitions.default};
`;

const OrdersGrid = styled.div`
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 20px;
`;

const OrderCard = styled.div`
  background-color: #ffffff;
  border-radius: ${theme.radii.lg};
  border: 1px solid ${theme.colors.borderLight};
  padding: 20px;
  box-shadow: ${theme.shadows.sm};
  display: flex;
  flex-direction: column;
  gap: 14px;
`;

const CardTop = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding-bottom: 12px;
  border-bottom: 1px solid ${theme.colors.borderLight};
`;

const CustomerName = styled.div`
  font-size: 15px;
  font-weight: 700;
  color: ${theme.colors.text};
`;

const OrderTime = styled.div`
  font-size: 12px;
  color: ${theme.colors.textMuted};
`;

const ItemsList = styled.div`
  display: flex;
  flex-direction: column;
  gap: 8px;
`;

const ItemRow = styled.div`
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
`;

const ItemInfo = styled.div`
  display: flex;
  align-items: center;
  gap: 8px;
`;

const ActionsRow = styled.div`
  display: flex;
  gap: 8px;
  margin-top: auto;
  padding-top: 14px;
  border-top: 1px dashed ${theme.colors.borderLight};
  flex-wrap: wrap;
`;

const LoadingText = styled.div`
  text-align: center;
  padding: 60px;
  font-size: 14px;
  color: ${theme.colors.textMuted};
`;

export const RestaurantOrdersPage: FC = () => {
  const navigate = useNavigate();

  const [filterStatus, setFilterStatus] = useState<string>("ALL");
  const [backendOrders, setBackendOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [actionInProgress, setActionInProgress] = useState<string | null>(null);

  // Dashboard Summary State
  const [dashboardSummary, setDashboardSummary] =
    useState<RestaurantDashboardSummary | null>(null);
  const [dashboardLoading, setDashboardLoading] = useState<boolean>(true);
  const [dashboardError, setDashboardError] = useState<string | null>(null);
  const [isNoRestaurant, setIsNoRestaurant] = useState<boolean>(false);

  const fetchDashboardSummary = useCallback(async () => {
    setDashboardLoading(true);
    setDashboardError(null);
    setIsNoRestaurant(false);
    try {
      const res = await restaurantDashboardApi.getDashboardSummary();
      if (res.success && res.data) {
        setDashboardSummary(res.data);
      } else {
        setDashboardError(
          res.message || "Failed to retrieve dashboard metrics.",
        );
        setDashboardSummary(null);
      }
    } catch (err: any) {
      console.error("Error fetching restaurant dashboard metrics:", err);
      if (err?.response?.status === 404) {
        setIsNoRestaurant(true);
        setDashboardError(
          err?.response?.data?.message ||
            "No registered restaurant found. Please complete restaurant onboarding.",
        );
      } else {
        const apiMessage =
          err?.response?.data?.message ||
          err?.message ||
          "Failed to fetch restaurant dashboard metrics.";
        setDashboardError(apiMessage);
      }
      setDashboardSummary(null);
    } finally {
      setDashboardLoading(false);
    }
  }, []);

  useEffect(() => {
    let isMounted = true;

    const loadDashboard = async () => {
      setDashboardLoading(true);
      setDashboardError(null);
      setIsNoRestaurant(false);
      try {
        const res = await restaurantDashboardApi.getDashboardSummary();
        if (isMounted) {
          if (res.success && res.data) {
            setDashboardSummary(res.data);
          } else {
            setDashboardError(
              res.message || "Failed to retrieve dashboard metrics.",
            );
            setDashboardSummary(null);
          }
        }
      } catch (err: any) {
        if (isMounted) {
          console.error("Error fetching restaurant dashboard metrics:", err);
          if (err?.response?.status === 404) {
            setIsNoRestaurant(true);
            setDashboardError(
              err?.response?.data?.message ||
                "No registered restaurant found. Please complete restaurant onboarding.",
            );
          } else {
            const apiMessage =
              err?.response?.data?.message ||
              err?.message ||
              "Failed to fetch restaurant dashboard metrics.";
            setDashboardError(apiMessage);
          }
          setDashboardSummary(null);
        }
      } finally {
        if (isMounted) {
          setDashboardLoading(false);
        }
      }
    };

    loadDashboard();

    return () => {
      isMounted = false;
    };
  }, []);

  const fetchRestaurantOrders = async () => {
    setLoading(true);
    try {
      const statusParam =
        filterStatus !== "ALL" && filterStatus !== "ACTIVE"
          ? filterStatus
          : undefined;
      const res = await orderApi.getRestaurantOrders(statusParam);
      if (res.success && res.data) {
        setBackendOrders(res.data.map(mapOrderResponseToOrder));
      } else {
        setBackendOrders([]);
      }
    } catch (err: any) {
      console.error("Error fetching restaurant orders", err);
      const apiMessage =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to fetch restaurant orders.";
      setErrorMsg(apiMessage);
      setBackendOrders([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchRestaurantOrders();
  }, [filterStatus]);

  const orders = backendOrders;

  const [errorMsg, setErrorMsg] = useState<string>("");

  const handleUpdateStatus = async (
    orderGuid: string,
    newStatus: OrderStatus,
  ) => {
    setActionInProgress(orderGuid);
    setErrorMsg("");
    try {
      const res = await orderApi.updateOrderStatus(orderGuid, newStatus);
      if (res.success && res.data) {
        // Refresh both order list and dashboard summary from backend
        await Promise.all([fetchRestaurantOrders(), fetchDashboardSummary()]);
      } else {
        setErrorMsg(res.message || "Failed to update status on backend.");
      }
    } catch (err: any) {
      console.error(`Failed to update status for order ${orderGuid}`, err);
      const apiMessage =
        err?.response?.data?.message ||
        err?.message ||
        "Failed to update order status.";
      setErrorMsg(`Failed to update order status: ${apiMessage}`);
    } finally {
      setActionInProgress(null);
    }
  };

  // Filter orders
  const filteredOrders = orders.filter((o) => {
    if (filterStatus === "ALL") return true;
    if (filterStatus === "ACTIVE")
      return [
        "PLACED",
        "ACCEPTED",
        "PREPARING",
        "READY",
        "OUT_FOR_DELIVERY",
      ].includes(o.status);
    return o.status === filterStatus;
  });

  const activeOrdersInQueue = orders.filter((o) =>
    ["PLACED", "ACCEPTED", "PREPARING", "READY", "OUT_FOR_DELIVERY"].includes(
      o.status,
    ),
  ).length;

  return (
    <PageContainer>
      <PageHeader>
        <div>
          <Title>Live Kitchen Orders</Title>
          <p style={{ fontSize: "13px", color: theme.colors.textMuted }}>
            Real-time incoming orders and fulfillment workflow
          </p>
        </div>
      </PageHeader>

      {errorMsg && (
        <div
          style={{
            color: theme.colors.danger,
            marginBottom: "16px",
            fontWeight: 600,
          }}
        >
          ⚠️ {errorMsg}
        </div>
      )}

      {dashboardError && (
        <div
          style={{
            backgroundColor: isNoRestaurant ? "#fffbeb" : "#fef2f2",
            border: `1px solid ${isNoRestaurant ? "#fcd34d" : "#fecaca"}`,
            borderRadius: theme.radii.md,
            padding: "12px 16px",
            marginBottom: "16px",
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            flexWrap: "wrap",
            gap: "12px",
            color: isNoRestaurant ? "#92400e" : theme.colors.danger,
            fontSize: "14px",
            fontWeight: 500,
          }}
        >
          <div>⚠️ {dashboardError}</div>
          {isNoRestaurant ? (
            <Button
              size="sm"
              onClick={() => navigate("/restaurant/onboarding")}
            >
              Register Your Restaurant ➔
            </Button>
          ) : (
            <Button
              size="sm"
              variant="outline"
              onClick={fetchDashboardSummary}
            >
              Retry
            </Button>
          )}
        </div>
      )}

      {/* Metrics */}
      <StatsRow>
        <StatCard>
          <StatLabel>Active Orders</StatLabel>
          <StatValue style={{ color: theme.colors.primary }}>
            {dashboardLoading ? (
              <SkeletonValue />
            ) : dashboardSummary !== null ? (
              dashboardSummary.activeOrders
            ) : (
              "—"
            )}
          </StatValue>
        </StatCard>

        <StatCard>
          <StatLabel>Total Lifetime Orders</StatLabel>
          <StatValue>
            {dashboardLoading ? (
              <SkeletonValue />
            ) : dashboardSummary !== null ? (
              dashboardSummary.totalLifetimeOrders
            ) : (
              "—"
            )}
          </StatValue>
        </StatCard>

        <StatCard>
          <StatLabel>Total Revenue</StatLabel>
          <StatValue style={{ color: theme.colors.veg }}>
            {dashboardLoading ? (
              <SkeletonValue />
            ) : dashboardSummary !== null ? (
              formatCurrency(dashboardSummary.totalRevenue)
            ) : (
              "—"
            )}
          </StatValue>
        </StatCard>
      </StatsRow>


      {/* Status Filters */}
      <FilterTabs>
        <TabPill
          $active={filterStatus === "ALL"}
          onClick={() => setFilterStatus("ALL")}
        >
          All Orders ({orders.length})
        </TabPill>
        <TabPill
          $active={filterStatus === "ACTIVE"}
          onClick={() => setFilterStatus("ACTIVE")}
        >
          Active ({activeOrdersInQueue})
        </TabPill>
        <TabPill
          $active={filterStatus === "PLACED"}
          onClick={() => setFilterStatus("PLACED")}
        >
          New (Placed)
        </TabPill>
        <TabPill
          $active={filterStatus === "ACCEPTED"}
          onClick={() => setFilterStatus("ACCEPTED")}
        >
          Accepted
        </TabPill>
        <TabPill
          $active={filterStatus === "PREPARING"}
          onClick={() => setFilterStatus("PREPARING")}
        >
          Cooking
        </TabPill>
        <TabPill
          $active={filterStatus === "READY"}
          onClick={() => setFilterStatus("READY")}
        >
          Ready
        </TabPill>
        <TabPill
          $active={filterStatus === "OUT_FOR_DELIVERY"}
          onClick={() => setFilterStatus("OUT_FOR_DELIVERY")}
        >
          Out for Delivery
        </TabPill>
        <TabPill
          $active={filterStatus === "DELIVERED"}
          onClick={() => setFilterStatus("DELIVERED")}
        >
          Delivered
        </TabPill>
      </FilterTabs>

      {/* Orders Grid */}
      {loading ? (
        <LoadingText>Loading kitchen orders...</LoadingText>
      ) : filteredOrders.length === 0 ? (
        <EmptyState
          icon="📋"
          title="No Orders in this queue"
          description="There are currently no orders matching this filter."
        />
      ) : (
        <OrdersGrid>
          {filteredOrders.map((order) => (
            <OrderCard key={order.orderGuid}>
              <CardTop>
                <div>
                  <CustomerName>{order.userName}</CustomerName>
                  <OrderTime>
                    #{order.orderNumber || order.orderGuid} •{" "}
                    {new Date(order.createdAt).toLocaleTimeString([], {
                      hour: "2-digit",
                      minute: "2-digit",
                    })}
                  </OrderTime>
                </div>
                <OrderStatusBadge status={order.status} />
              </CardTop>

              <ItemsList>
                {order.items.map((it, idx) => (
                  <ItemRow key={idx}>
                    <ItemInfo>
                      <VegNonVegBadge isVeg={it.isVeg} />
                      <span>{it.name}</span>
                    </ItemInfo>
                    <strong>× {it.quantity}</strong>
                  </ItemRow>
                ))}
              </ItemsList>

              <div
                style={{
                  fontSize: "13px",
                  fontWeight: 700,
                  color: theme.colors.secondary,
                }}
              >
                Total: ₹{order.grandTotal} ({order.paymentMethod})
              </div>

              {order.orderNotes && (
                <div
                  style={{
                    fontSize: "12px",
                    background: theme.colors.warningLight,
                    padding: "6px 10px",
                    borderRadius: "4px",
                    color: "#92400e",
                  }}
                >
                  Note: "{order.orderNotes}"
                </div>
              )}

              {/* Status transition action buttons */}
              <ActionsRow>
                {order.status === "PLACED" && (
                  <>
                    <Button
                      size="sm"
                      disabled={actionInProgress === order.orderGuid}
                      onClick={() =>
                        handleUpdateStatus(order.orderGuid, "ACCEPTED")
                      }
                    >
                      Accept Order
                    </Button>
                    <Button
                      variant="danger"
                      size="sm"
                      disabled={actionInProgress === order.orderGuid}
                      onClick={() =>
                        handleUpdateStatus(order.orderGuid, "REJECTED")
                      }
                    >
                      Reject
                    </Button>
                  </>
                )}

                {order.status === "ACCEPTED" && (
                  <Button
                    size="sm"
                    disabled={actionInProgress === order.orderGuid}
                    onClick={() =>
                      handleUpdateStatus(order.orderGuid, "PREPARING")
                    }
                  >
                    Start Preparing (Cooking)
                  </Button>
                )}

                {order.status === "PREPARING" && (
                  <Button
                    size="sm"
                    disabled={actionInProgress === order.orderGuid}
                    onClick={() => handleUpdateStatus(order.orderGuid, "READY")}
                  >
                    Mark Ready ➔
                  </Button>
                )}

                {order.status === "READY" && (
                  <Button
                    size="sm"
                    disabled={actionInProgress === order.orderGuid}
                    onClick={() =>
                      handleUpdateStatus(order.orderGuid, "OUT_FOR_DELIVERY")
                    }
                  >
                    Handover to Rider ➔
                  </Button>
                )}

                {order.status === "OUT_FOR_DELIVERY" && (
                  <Button
                    variant="secondary"
                    size="sm"
                    disabled={actionInProgress === order.orderGuid}
                    onClick={() =>
                      handleUpdateStatus(order.orderGuid, "DELIVERED")
                    }
                  >
                    Mark as Delivered ✓
                  </Button>
                )}
              </ActionsRow>
            </OrderCard>
          ))}
        </OrdersGrid>
      )}
    </PageContainer>
  );
};
