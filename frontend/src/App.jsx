import { useEffect, useMemo, useState } from "react";
import axios from "axios";
import {
  Bell,
  Boxes,
  Building2,
  CalendarDays,
  ChevronRight,
  Clock3,
  History,
  LayoutDashboard,
  LogOut,
  Menu,
  Package,
  PackageCheck,
  Plus,
  Search,
  ShieldCheck,
  UserRound,
  Users,
  X,
} from "lucide-react";
import "./App.css";

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "",
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("arrivo_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

const statusStyles = {
  RECEIVED: "bg-blue-50 text-blue-700",
  SCHEDULED: "bg-amber-50 text-amber-700",
  DELIVERED: "bg-emerald-50 text-emerald-700",
  BOOKED: "bg-amber-50 text-amber-700",
  COMPLETED: "bg-emerald-50 text-emerald-700",
  CANCELLED: "bg-slate-100 text-slate-600",
};

function formatDate(value) {
  if (!value) return "—";
  return new Intl.DateTimeFormat("en-IN", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  }).format(new Date(`${value}T00:00:00`));
}

function formatTime(value) {
  if (!value) return "—";
  const [hours, minutes] = value.split(":").map(Number);
  return new Intl.DateTimeFormat("en-IN", {
    hour: "numeric",
    minute: "2-digit",
  }).format(new Date(2026, 0, 1, hours, minutes));
}

function StatusBadge({ status }) {
  return (
    <span
      className={`inline-flex rounded-full px-2.5 py-1 text-xs font-bold ${
        statusStyles[status] || "bg-slate-100 text-slate-600"
      }`}
    >
      {status || "UNKNOWN"}
    </span>
  );
}

function LoginPage({ onLogin }) {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [mode, setMode] = useState("login");
  const [accountType, setAccountType] = useState("resident");
  const [organizations, setOrganizations] = useState([]);
  const [organizationId, setOrganizationId] = useState("");
  const [fullName, setFullName] = useState("");
  const [phone, setPhone] = useState("");
  const [apartment, setApartment] = useState("");
  const [building, setBuilding] = useState("");
  const [organizationName, setOrganizationName] = useState("");
  const [organizationEmail, setOrganizationEmail] = useState("");
  const [contactPhone, setContactPhone] = useState("");
  const [address, setAddress] = useState("");
  const [city, setCity] = useState("");
  const [stateName, setStateName] = useState("");
  const [pincode, setPincode] = useState("");

  useEffect(() => {
    if (mode !== "register" || accountType !== "resident") return;
    api.get("/api/organizations")
      .then(({ data }) => setOrganizations(data))
      .catch(() => setOrganizations([]));
  }, [mode, accountType]);

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    setLoading(true);

    if (mode === "register") {
      try {
        const normalizedEmail = email.trim().toLowerCase();
        if (accountType === "resident") {
          if (!organizationId) {
            setError("Select a society for your resident account.");
            return;
          }
          await api.post("/api/users", {
            fullName,
            email: normalizedEmail,
            phone,
            password,
            role: "RESIDENT",
            apartmentNumber: apartment,
            buildingName: building,
            status: "ACTIVE",
          }, {
            params: { organizationId },
          });
        } else {
          const { data: organization } = await api.post(
            "/api/organizations/with-admin",
            {
              organization: {
                organizationName: organizationName.trim(),
                organizationEmail: organizationEmail.trim().toLowerCase(),
                contactPhone: contactPhone.trim(),
                organizationType: "RESIDENTIAL_SOCIETY",
                address: address.trim(),
                city: city.trim(),
                state: stateName.trim(),
                pincode: pincode.trim(),
              },
              admin: {
                fullName: fullName.trim(),
                email: normalizedEmail,
                phone: phone.trim(),
                password,
              },
            },
          );
          if (!organization?.id) {
            throw new Error("Organization account was not created.");
          }
        }

        setMode("login");
        setPassword("");
        setError("");
        setFullName("");
        setPhone("");
        setApartment("");
        setBuilding("");
        setOrganizationName("");
        setOrganizationEmail("");
        setOrganizationEmail("");
        setContactPhone("");
        setAddress("");
        setCity("");
        setStateName("");
        setPincode("");
        window.alert("Account created successfully. Sign in to continue.");
      } catch (requestError) {
        setError(
          requestError.response?.data?.message ||
            "Could not create the account. Check your details.",
        );
      } finally {
        setLoading(false);
      }
      return;
    }

    try {
      const { data } = await api.post("/api/auth/login", { email, password });
      onLogin(data);
    } catch (requestError) {
      setError(
        requestError.response?.data?.message ||
          "Could not sign in. Check your email and password.",
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-shell">
      <aside className="login-story">
        <div className="login-brand">
          <span className="login-brand-mark">
            <PackageCheck size={24} />
          </span>
          <span>Arrivo</span>
        </div>
        <div className="login-story-copy">
          <div className="login-story-icon">
            <Building2 size={28} />
          </div>
          <p className="login-kicker">Society Parcel Management</p>
          <h1>Every parcel,<br />right on time.</h1>
          <p className="login-description">
            Schedule handovers, track deliveries, and keep residents informed
            from one organized workspace.
          </p>
        </div>
        <div className="login-story-foot">
          <ShieldCheck size={17} />
          Secure society parcel operations
        </div>
      </aside>

      <main className="login-main">
        <form className="login-card" onSubmit={handleSubmit}>
          <div>
            <p className="login-kicker">
              {mode === "login" ? "Welcome back" : "Create account"}
            </p>
            <h2>{mode === "login" ? "Sign in to Arrivo" : "Join Arrivo"}</h2>
            <p className="login-subtitle">
              {mode === "login"
                ? "Use your registered account credentials."
                : "Choose the account type that matches your role."}
            </p>
          </div>

          {mode === "login" ? (
            <button
              type="button"
              className="create-account-link"
              onClick={() => {
                setError("");
                setMode("register");
              }}
            >
              Create an account
              <ChevronRight size={16} />
            </button>
          ) : (
            <>
              <div className="account-type-tabs" aria-label="Account type">
                <button
                  type="button"
                  className={accountType === "resident" ? "active" : ""}
                  onClick={() => {
                    setAccountType("resident");
                    setError("");
                  }}
                >
                  <UserRound size={17} />
                  Resident
                </button>
                <button
                  type="button"
                  className={accountType === "organization" ? "active" : ""}
                  onClick={() => {
                    setAccountType("organization");
                    setError("");
                  }}
                >
                  <Building2 size={17} />
                  Organization
                </button>
              </div>
              <button
                type="button"
                className="create-account-link back-link"
                onClick={() => {
                  setError("");
                  setMode("login");
                }}
              >
                Back to sign in
              </button>
            </>
          )}

          {error && (
            <div className="login-error" role="alert" aria-live="polite">
              {error}
            </div>
          )}

          {mode === "register" && (
            <div className="register-fields">
              {accountType === "resident" ? (
                <>
                  <div className="login-field">
                    <label htmlFor="society">Society / Organization</label>
                    <select
                      id="society"
                      name="organizationId"
                      value={organizationId}
                      onChange={(event) => setOrganizationId(event.target.value)}
                      required
                    >
                      <option value="">Select your society</option>
                      {organizations.map((organization) => (
                        <option key={organization.id} value={organization.id}>
                          {organization.organizationName}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div className="login-field">
                    <label htmlFor="full-name">Full name</label>
                    <input
                      id="full-name"
                      name="fullName"
                      autoComplete="name"
                      value={fullName}
                      onChange={(event) => setFullName(event.target.value)}
                      placeholder="Your full name"
                      required
                    />
                  </div>
                  <div className="register-grid">
                    <div className="login-field">
                      <label htmlFor="building">Building</label>
                      <input
                        id="building"
                        name="buildingName"
                        value={building}
                        onChange={(event) => setBuilding(event.target.value)}
                        placeholder="A wing"
                        required
                      />
                    </div>
                    <div className="login-field">
                      <label htmlFor="apartment">Apartment</label>
                      <input
                        id="apartment"
                        name="apartmentNumber"
                        value={apartment}
                        onChange={(event) => setApartment(event.target.value)}
                        placeholder="101"
                        required
                      />
                    </div>
                  </div>
                  <div className="login-field">
                    <label htmlFor="resident-phone">Phone number</label>
                    <input
                      id="resident-phone"
                      name="phone"
                      type="tel"
                      autoComplete="tel"
                      value={phone}
                      onChange={(event) => setPhone(event.target.value)}
                      placeholder="9876543210"
                      required
                    />
                  </div>
                </>
              ) : (
                <>
                  <div className="login-field">
                    <label htmlFor="organization-name">Organization name</label>
                    <input
                      id="organization-name"
                      name="organizationName"
                      value={organizationName}
                      onChange={(event) => setOrganizationName(event.target.value)}
                      placeholder="Arrivo Society"
                      required
                    />
                  </div>
                  <div className="login-field">
                    <label htmlFor="organization-email">Organization email</label>
                    <input
                      id="organization-email"
                      name="organizationEmail"
                      type="email"
                      autoComplete="email"
                      spellCheck={false}
                      value={organizationEmail}
                      onChange={(event) => setOrganizationEmail(event.target.value)}
                      placeholder="society@example.com"
                      required
                    />
                  </div>
                  <div className="login-field">
                    <label htmlFor="contact-phone">Organization phone</label>
                    <input
                      id="contact-phone"
                      name="contactPhone"
                      type="tel"
                      autoComplete="tel"
                      value={contactPhone}
                      onChange={(event) => setContactPhone(event.target.value)}
                      placeholder="9876543210"
                      required
                    />
                  </div>
                  <div className="login-field">
                    <label htmlFor="address">Address</label>
                    <input
                      id="address"
                      name="address"
                      value={address}
                      onChange={(event) => setAddress(event.target.value)}
                      placeholder="Society address"
                      required
                    />
                  </div>
                  <div className="register-grid">
                    <div className="login-field">
                      <label htmlFor="city">City</label>
                      <input
                        id="city"
                        name="city"
                        value={city}
                        onChange={(event) => setCity(event.target.value)}
                        placeholder="Pune"
                        required
                      />
                    </div>
                    <div className="login-field">
                      <label htmlFor="pincode">Pincode</label>
                      <input
                        id="pincode"
                        name="pincode"
                        value={pincode}
                        onChange={(event) => setPincode(event.target.value)}
                        placeholder="411001"
                        required
                      />
                    </div>
                  </div>
                  <div className="login-field">
                    <label htmlFor="state">State</label>
                    <input
                      id="state"
                      name="state"
                      value={stateName}
                      onChange={(event) => setStateName(event.target.value)}
                      placeholder="Maharashtra"
                      required
                    />
                  </div>
                  <div className="form-section-heading">
                    <p>Admin Account</p>
                    <span>These credentials are used only to sign in.</span>
                  </div>
                  <div className="login-field">
                    <label htmlFor="admin-name">Admin full name</label>
                    <input
                      id="admin-name"
                      name="fullName"
                      autoComplete="name"
                      value={fullName}
                      onChange={(event) => setFullName(event.target.value)}
                      placeholder="Enter admin's full name"
                      required
                    />
                  </div>
                  <div className="login-field">
                    <label htmlFor="phone">Admin phone number</label>
                    <input
                      id="phone"
                      name="phone"
                      type="tel"
                      autoComplete="tel"
                      value={phone}
                      onChange={(event) => setPhone(event.target.value)}
                      placeholder="9876543210"
                      required
                    />
                  </div>
                </>
              )}
            </div>
          )}

          <div className="login-field">
            <label htmlFor="email">
              {mode === "register" && accountType === "organization"
                ? "Admin email address"
                : "Email address"}
            </label>
            <input
              id="email"
              name={mode === "register" && accountType === "organization"
                ? "adminEmail"
                : "email"}
              type="email"
              autoComplete="email"
              spellCheck={false}
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              onBlur={() => setEmail(email.trim().toLowerCase())}
              placeholder={
                mode === "register" && accountType === "organization"
                  ? "admin@yourorganization.com"
                  : "you@example.com"
              }
              required
            />
          </div>

          <div className="login-field">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              name="password"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              placeholder="Enter your password"
              minLength={mode === "register" ? 8 : undefined}
              required
            />
          </div>

          <button className="login-submit" type="submit" disabled={loading}>
            {loading
              ? mode === "login"
                ? "Signing in…"
                : "Creating account…"
              : mode === "login"
                ? "Sign In"
                : "Create Account"}
            {!loading && <ChevronRight size={18} />}
          </button>
        </form>
      </main>
    </div>
  );
}

function DashboardLayout({
  children,
  role,
  activeTab,
  setActiveTab,
  onLogout,
  userName,
}) {
  const [mobileOpen, setMobileOpen] = useState(false);
  const isResident = role === "RESIDENT";
  const isCourier = role === "COURIER";

  const navItems = isResident
    ? [
        { id: "overview", label: "Overview", icon: LayoutDashboard },
        { id: "parcels", label: "My Parcels", icon: Package },
        { id: "schedule", label: "My Schedule", icon: CalendarDays },
        { id: "history", label: "History", icon: History },
      ]
    : isCourier
        ? [
            { id: "overview", label: "Overview", icon: LayoutDashboard },
            { id: "assigned", label: "Assigned Deliveries", icon: Package },
            { id: "history", label: "Delivery History", icon: History },
          ]
        : [
        { id: "overview", label: "Overview", icon: LayoutDashboard },
        { id: "parcels", label: "All Parcels", icon: Boxes },
        { id: "residents", label: "Residents", icon: Users },
        { id: "schedule", label: "Handover Schedule", icon: CalendarDays },
      ];

  const currentPage =
    navItems.find((item) => item.id === activeTab)?.label || "Overview";

  const initials = (userName || "User")
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join("");

  const selectTab = (tab) => {
    setActiveTab(tab);
    setMobileOpen(false);
  };

  return (
    <div className="dashboard-shell">
      {mobileOpen && (
        <button
          type="button"
          aria-label="Close navigation"
          className="mobile-overlay"
          onClick={() => setMobileOpen(false)}
        />
      )}

      <aside className={`dashboard-sidebar ${mobileOpen ? "is-open" : ""}`}>
        <div className="sidebar-brand-row">
          <button
            type="button"
            className="sidebar-brand"
            onClick={() => selectTab("overview")}
          >
            <span className="sidebar-brand-mark">
              <PackageCheck size={22} />
            </span>
            <span>
              <strong>Arrivo.</strong>
              <small>Parcel management</small>
            </span>
          </button>
          <button
            type="button"
            className="sidebar-close"
            onClick={() => setMobileOpen(false)}
            aria-label="Close menu"
          >
            <X size={20} />
          </button>
        </div>

        <div className="workspace-card">
          <span className="workspace-icon">
            {isResident ? <UserRound size={20} /> :
              isCourier ? <Package size={20} /> :
              <Building2 size={20} />}
          </span>
          <span>
            <strong>
              {isResident ? "Resident Portal" :
                isCourier ? "Courier Portal" :
                "Admin Portal"}
            </strong>
            <small>
              {isResident ? "Personal workspace" :
                isCourier ? "Delivery operations" :
                "Management workspace"}
            </small>
          </span>
        </div>

        <nav className="sidebar-nav" aria-label="Main navigation">
          <p>Workspace</p>
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = activeTab === item.id;
            return (
              <button
                key={item.id}
                type="button"
                className={`nav-item ${active ? "active" : ""}`}
                onClick={() => selectTab(item.id)}
                aria-current={active ? "page" : undefined}
              >
                <Icon size={19} />
                <span>{item.label}</span>
                {active && <ChevronRight size={16} />}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-footer">
          <div className="workspace-tip">
            <ShieldCheck size={17} />
            <div>
              <strong>Secure workspace</strong>
              <span>Parcel activity stays organized.</span>
            </div>
          </div>
          <button type="button" className="logout-button" onClick={onLogout}>
            <LogOut size={18} />
            Sign out
          </button>
        </div>
      </aside>

      <section className="dashboard-content">
        <header className="dashboard-topbar">
          <div className="topbar-title">
            <button
              type="button"
              className="mobile-menu-button"
              onClick={() => setMobileOpen(true)}
              aria-label="Open menu"
            >
              <Menu size={20} />
            </button>
            <div>
              <small>
                {isResident ? "Resident workspace" :
                  isCourier ? "Courier workspace" :
                  "Admin workspace"}
              </small>
              <h1>{currentPage}</h1>
            </div>
          </div>

          <div className="topbar-actions">
            <button type="button" className="icon-button" aria-label="Notifications">
              <Bell size={19} />
            </button>
            <div className="profile">
              <div className="profile-copy">
                <strong>{userName || "User"}</strong>
                <span>
                  {isResident ? "Resident" :
                    isCourier ? "Courier" :
                    "Admin"}
                </span>
              </div>
              <div className="profile-avatar">{initials}</div>
            </div>
          </div>
        </header>

        <main className="dashboard-main">{children}</main>
      </section>
    </div>
  );
}

function MetricCard({ icon: Icon, label, value, tone }) {
  return (
    <article className="metric-card">
      <span className={`metric-icon ${tone}`}><Icon size={21} /></span>
      <div>
        <strong>{value ?? 0}</strong>
        <span>{label}</span>
      </div>
    </article>
  );
}

function EmptyState({ title, description, actionLabel, onAction }) {
  return (
    <div className="empty-state">
      <span><Package size={24} /></span>
      <h3>{title}</h3>
      <p>{description}</p>
      {actionLabel && (
        <button type="button" onClick={onAction}>
          {actionLabel}
        </button>
      )}
    </div>
  );
}

function ResidentOverview({ user, setActiveTab }) {
  const [dashboard, setDashboard] = useState(null);
  const [parcels, setParcels] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        const residentId = user.userId;
        const [summary, parcelResponse] = await Promise.all([
          api.get(`/api/dashboard/resident/${residentId}`),
          api.get(`/api/parcels/resident/${residentId}`),
        ]);
        setDashboard(summary.data);
        setParcels(parcelResponse.data);
      } catch {
        setDashboard(null);
        setParcels([]);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [user.userId]);

  const recentParcels = parcels.slice(0, 5);

  return (
    <div className="page-stack">
      <section className="resident-hero">
        <div className="hero-copy">
          <p>Good to see you</p>
          <h2>Manage your parcels<br />with confidence.</h2>
          <span>Schedule a handover or track your latest parcel activity.</span>
          <button type="button" onClick={() => setActiveTab("schedule")}>
            <CalendarDays size={18} />
            Schedule Handover
          </button>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="hero-ring hero-ring-one" />
          <div className="hero-ring hero-ring-two" />
          <div className="hero-box">
            <PackageCheck size={58} />
          </div>
        </div>
      </section>

      {loading ? (
        <div className="loading-state">Loading workspace…</div>
      ) : (
        <>
          <section className="metric-grid" aria-label="Parcel summary">
            <MetricCard icon={Package} label="Received" value={dashboard?.receivedParcels} tone="blue" />
            <MetricCard icon={CalendarDays} label="Scheduled" value={dashboard?.scheduledParcels} tone="amber" />
            <MetricCard icon={PackageCheck} label="Delivered" value={dashboard?.deliveredParcels} tone="green" />
            <MetricCard icon={Clock3} label="Active Bookings" value={dashboard?.activeBookings} tone="purple" />
          </section>

          <section className="content-grid">
            <article className="panel parcels-panel">
              <div className="panel-heading">
                <div>
                  <p>Parcel activity</p>
                  <h2>Recent parcels</h2>
                </div>
                <button type="button" onClick={() => setActiveTab("parcels")}>
                  View all
                  <ChevronRight size={16} />
                </button>
              </div>

              {recentParcels.length ? (
                <div className="parcel-list">
                  {recentParcels.map((parcel) => (
                    <div className="parcel-row" key={parcel.id}>
                      <span className="parcel-icon"><Package size={19} /></span>
                      <div className="parcel-copy">
                        <strong>{parcel.trackingNumber}</strong>
                        <span>{parcel.courierName || "Courier"} · {parcel.apartmentNumber || "Apartment"}</span>
                      </div>
                      <StatusBadge status={parcel.status} />
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  title="No parcels yet"
                  description="Incoming parcels will appear here."
                />
              )}
            </article>

            <article className="panel quick-panel">
              <div className="panel-heading">
                <div>
                  <p>Quick action</p>
                  <h2>Book a handover</h2>
                </div>
              </div>
              <div className="quick-action">
                <span><CalendarDays size={22} /></span>
                <div>
                  <strong>Choose a time</strong>
                  <p>Reserve an available delivery window for a received parcel.</p>
                </div>
              </div>
              <button
                type="button"
                className="primary-button"
                onClick={() => setActiveTab("schedule")}
              >
                <Plus size={17} />
                Schedule handover
              </button>
            </article>
          </section>
        </>
      )}
    </div>
  );
}

function ResidentParcels({ user }) {
  const [parcels, setParcels] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get(`/api/parcels/resident/${user.userId}`)
      .then(({ data }) => setParcels(data))
      .finally(() => setLoading(false));
  }, [user.userId]);

  const filtered = useMemo(() => {
    const term = search.trim().toLowerCase();
    if (!term) return parcels;
    return parcels.filter((parcel) =>
      [parcel.trackingNumber, parcel.courierName, parcel.status]
        .join(" ")
        .toLowerCase()
        .includes(term),
    );
  }, [parcels, search]);

  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p>Resident</p>
          <h2>My Parcels</h2>
        </div>
        <div className="search-box">
          <Search size={17} />
          <label className="sr-only" htmlFor="parcel-search">Search parcels</label>
          <input
            id="parcel-search"
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search parcels…"
          />
        </div>
      </div>

      <article className="panel table-panel">
        {loading ? (
          <div className="loading-state">Loading parcels…</div>
        ) : filtered.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Tracking Number</th>
                  <th>Courier</th>
                  <th>Received</th>
                  <th>Storage</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((parcel) => (
                  <tr key={parcel.id}>
                    <td><strong>{parcel.trackingNumber}</strong></td>
                    <td>{parcel.courierName || "—"}</td>
                    <td>{formatDate(parcel.receivedAt?.slice(0, 10))}</td>
                    <td>{parcel.storageLocation || "—"}</td>
                    <td><StatusBadge status={parcel.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState
            title="No matching parcels"
            description="Try another tracking number, courier, or status."
          />
        )}
      </article>
    </section>
  );
}

function ResidentSchedule({ user }) {
  const [parcels, setParcels] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [availabilities, setAvailabilities] = useState([]);
  const [date, setDate] = useState("");
  const [parcelId, setParcelId] = useState("");
  const [windowId, setWindowId] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    Promise.all([
      api.get(`/api/parcels/resident/${user.userId}`),
      api.get(`/api/delivery-slots/resident/${user.userId}`),
    ]).then(([parcelResponse, bookingResponse]) => {
      setParcels(parcelResponse.data.filter((parcel) => parcel.status === "RECEIVED"));
      setBookings(bookingResponse.data);
    }).catch(() => {
      setParcels([]);
      setBookings([]);
    });
  }, [user.userId]);

  useEffect(() => {
    if (!date || !user.organizationId) {
      return;
    }
    api.get(
      `/api/delivery-slots/availability/organization/${user.organizationId}/date/${date}`,
    ).then(({ data }) => setAvailabilities(data))
      .catch(() => setAvailabilities([]));
  }, [date, user.organizationId]);

  const submitBooking = async (event) => {
    event.preventDefault();
    setMessage("");
    const availability = availabilities.find((item) => String(item.id) === windowId);
    if (!parcelId || !availability) {
      setMessage("Choose a parcel and available time window.");
      return;
    }
    setLoading(true);
    try {
      await api.post("/api/delivery-slots/book", null, {
        params: {
          parcelId,
          residentId: user.userId,
          organizationId: user.organizationId,
          deliveryDate: availability.deliveryDate,
          startTime: availability.startTime,
          endTime: availability.endTime,
        },
      });
      setMessage("Handover booked successfully.");
      setWindowId("");
      const [parcelResponse, bookingResponse] = await Promise.all([
        api.get(`/api/parcels/resident/${user.userId}`),
        api.get(`/api/delivery-slots/resident/${user.userId}`),
      ]);
      setParcels(parcelResponse.data.filter((parcel) => parcel.status === "RECEIVED"));
      setBookings(bookingResponse.data);
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not book this slot.");
    } finally {
      setLoading(false);
    }
  };

  const cancelBooking = async (bookingId) => {
    if (!window.confirm("Cancel this handover?")) return;
    try {
      await api.patch(`/api/delivery-slots/${bookingId}/cancel`, null, {
        params: { residentId: user.userId },
      });
      setBookings((current) =>
        current.map((item) =>
          item.id === bookingId ? { ...item, status: "CANCELLED" } : item,
        ),
      );
      setMessage("Handover cancelled.");
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not cancel this booking.");
    }
  };

  return (
    <div className="schedule-layout">
      <section className="panel schedule-form-panel">
        <div className="panel-heading">
          <div>
            <p>New booking</p>
            <h2>Schedule a handover</h2>
          </div>
        </div>

        {message && <div className="inline-message" aria-live="polite">{message}</div>}

        <form onSubmit={submitBooking}>
          <div className="form-grid">
            <div className="form-field">
              <label htmlFor="parcel">Parcel</label>
              <select
                id="parcel"
                name="parcel"
                value={parcelId}
                onChange={(event) => setParcelId(event.target.value)}
                disabled={!parcels.length}
                required
              >
                <option value="">
                  {parcels.length
                    ? "Select received parcel"
                    : "No received parcels assigned"}
                </option>
                {parcels.map((parcel) => (
                  <option key={parcel.id} value={parcel.id}>
                    {parcel.trackingNumber}
                  </option>
                ))}
              </select>
              {!parcels.length && (
                <small className="form-field-hint">
                  Ask your organization to register an incoming parcel first.
                </small>
              )}
            </div>

            <div className="form-field">
              <label htmlFor="date">Delivery date</label>
              <input
                id="date"
                name="date"
                type="date"
                value={date}
                min={new Date().toISOString().slice(0, 10)}
                onChange={(event) => setDate(event.target.value)}
                required
              />
            </div>

            <div className="form-field form-field-wide">
              <label htmlFor="window">Available time window</label>
              <select
                id="window"
                name="window"
                value={windowId}
                onChange={(event) => setWindowId(event.target.value)}
                disabled={!availabilities.length}
                required
              >
                <option value="">
                  {date
                    ? availabilities.length
                      ? "Select a time window"
                      : "No available windows"
                    : "Choose a date first"}
                </option>
                {availabilities.map((item) => (
                  <option key={item.id} value={item.id}>
                    {formatTime(item.startTime)} – {formatTime(item.endTime)} ·
                    Capacity {item.capacity}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <button
            type="submit"
            className="primary-button"
            disabled={loading || !parcels.length}
          >
            <CalendarDays size={17} />
            {loading ? "Booking…" : "Confirm Booking"}
          </button>
        </form>
      </section>

      <section className="panel booking-list-panel">
        <div className="panel-heading">
          <div>
            <p>Upcoming activity</p>
            <h2>My handovers</h2>
          </div>
        </div>

        {bookings.length ? (
          <div className="booking-list">
            {bookings.map((booking) => (
              <article className="booking-card" key={booking.id}>
                <div className="booking-date">
                  <strong>{booking.deliveryDate?.slice(8, 10)}</strong>
                  <span>{booking.deliveryDate ? formatDate(booking.deliveryDate).split(" ").slice(1).join(" ") : ""}</span>
                </div>
                <div className="booking-copy">
                  <strong>{booking.parcel?.trackingNumber || `Parcel ${booking.parcel?.id || "—"}`}</strong>
                  <span>{formatTime(booking.startTime)} – {formatTime(booking.endTime)}</span>
                </div>
                <StatusBadge status={booking.status} />
                {booking.status === "BOOKED" && (
                  <button
                    type="button"
                    className="text-danger"
                    onClick={() => cancelBooking(booking.id)}
                  >
                    Cancel
                  </button>
                )}
              </article>
            ))}
          </div>
        ) : (
          <EmptyState
            title="No scheduled handovers"
            description="Choose an available time window to create a booking."
          />
        )}
      </section>
    </div>
  );
}

function ResidentHistory({ user }) {
  const [bookings, setBookings] = useState([]);
  useEffect(() => {
    api.get(`/api/delivery-slots/resident/${user.userId}`)
      .then(({ data }) => setBookings(data))
      .catch(() => setBookings([]));
  }, [user.userId]);

  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p>Resident</p>
          <h2>Booking History</h2>
        </div>
      </div>
      <article className="panel table-panel">
        {bookings.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Time</th>
                  <th>Parcel</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {bookings.map((booking) => (
                  <tr key={booking.id}>
                    <td>{formatDate(booking.deliveryDate)}</td>
                    <td>{formatTime(booking.startTime)} – {formatTime(booking.endTime)}</td>
                    <td>{booking.parcel?.trackingNumber || `#${booking.parcel?.id || "—"}`}</td>
                    <td><StatusBadge status={booking.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState
            title="No booking history"
            description="Completed and cancelled handovers will appear here."
          />
        )}
      </article>
    </section>
  );
}

function OrganizationOverview({ user, setActiveTab }) {
  const [dashboard, setDashboard] = useState(null);
  const [parcels, setParcels] = useState([]);

  useEffect(() => {
    Promise.all([
      api.get(`/api/dashboard/organization/${user.organizationId}`),
      api.get(`/api/parcels/organization/${user.organizationId}`),
    ]).then(([summary, parcelResponse]) => {
      setDashboard(summary.data);
      setParcels(parcelResponse.data);
    }).catch(() => {
      setDashboard(null);
      setParcels([]);
    });
  }, [user.organizationId]);

  return (
    <div className="page-stack">
      <section className="organization-hero">
        <div>
          <p>Operations overview</p>
          <h2>Parcel handovers at a glance</h2>
          <span>Monitor parcel flow and resident activity across the organization.</span>
        </div>
        <button type="button" onClick={() => setActiveTab("schedule")}>
          <Plus size={17} />
          Manage Availability
        </button>
      </section>

      <section className="metric-grid" aria-label="Organization summary">
        <MetricCard icon={Package} label="Received" value={dashboard?.receivedParcels} tone="blue" />
        <MetricCard icon={CalendarDays} label="Scheduled" value={dashboard?.scheduledParcels} tone="amber" />
        <MetricCard icon={PackageCheck} label="Delivered" value={dashboard?.deliveredParcels} tone="green" />
        <MetricCard icon={Users} label="Residents" value={dashboard?.residentCount} tone="purple" />
      </section>

      <section className="content-grid">
        <article className="panel parcels-panel">
          <div className="panel-heading">
            <div>
              <p>Latest activity</p>
              <h2>Recent parcels</h2>
            </div>
            <button type="button" onClick={() => setActiveTab("parcels")}>
              View all
              <ChevronRight size={16} />
            </button>
          </div>
          {parcels.length ? (
            <div className="parcel-list">
              {parcels.slice(0, 5).map((parcel) => (
                <div className="parcel-row" key={parcel.id}>
                  <span className="parcel-icon"><Package size={19} /></span>
                  <div className="parcel-copy">
                    <strong>{parcel.trackingNumber}</strong>
                    <span>{parcel.receiverName || "Resident"} · {parcel.buildingName || "Building"}</span>
                  </div>
                  <StatusBadge status={parcel.status} />
                </div>
              ))}
            </div>
          ) : (
            <EmptyState title="No parcels" description="New incoming parcels will appear here." />
          )}
        </article>

        <article className="panel quick-panel">
          <div className="panel-heading">
            <div>
              <p>Operations</p>
              <h2>Booking summary</h2>
            </div>
          </div>
          <div className="summary-list">
            <div><span>Active bookings</span><strong>{dashboard?.activeBookings ?? 0}</strong></div>
            <div><span>Completed bookings</span><strong>{dashboard?.completedBookings ?? 0}</strong></div>
            <div><span>Cancelled bookings</span><strong>{dashboard?.cancelledBookings ?? 0}</strong></div>
          </div>
        </article>
      </section>
    </div>
  );
}

function OrganizationParcels({ user }) {
  const [parcels, setParcels] = useState([]);
  const [search, setSearch] = useState("");
  const [trackingNumber, setTrackingNumber] = useState("");
  const [courierName, setCourierName] = useState("");
  const [senderName, setSenderName] = useState("");
  const [parcelDescription, setParcelDescription] = useState("");
  const [storageLocation, setStorageLocation] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    api.get(`/api/parcels/organization/${user.organizationId}`)
      .then(({ data }) => setParcels(data))
      .catch(() => setParcels([]));
  }, [user.organizationId]);

  const registerParcel = async (event) => {
    event.preventDefault();
    setMessage("");
    try {
      await api.post("/api/parcels", {
        trackingNumber: trackingNumber.trim() || null,
        courierName,
        senderName,
        parcelDescription,
        storageLocation,
        status: "RECEIVED",
      }, {
        params: {
          organizationId: user.organizationId,
        },
      });
      setTrackingNumber("");
      setCourierName("");
      setSenderName("");
      setParcelDescription("");
      setStorageLocation("");
      setMessage("Parcel registered successfully.");
      const { data } = await api.get(
        `/api/parcels/organization/${user.organizationId}`,
      );
      setParcels(data);
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not register this parcel.");
    }
  };

  const filtered = parcels.filter((parcel) =>
    [parcel.trackingNumber, parcel.receiverName, parcel.status]
      .join(" ")
      .toLowerCase()
      .includes(search.toLowerCase()),
  );

  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p>Organization</p>
          <h2>All Parcels</h2>
        </div>
        <div className="search-box">
          <Search size={17} />
          <label className="sr-only" htmlFor="organization-parcel-search">Search parcels</label>
          <input
            id="organization-parcel-search"
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search parcels…"
          />
        </div>
      </div>

      <article className="panel register-parcel-panel">
        <div className="panel-heading">
          <div>
            <p>Incoming delivery</p>
            <h2>Register Parcel</h2>
          </div>
        </div>
        {message && (
          <div className="inline-message" aria-live="polite">{message}</div>
        )}
        <form onSubmit={registerParcel}>
          <div className="form-grid parcel-register-grid">
            <div className="form-field">
              <label htmlFor="tracking-number">Tracking number <span>(optional)</span></label>
              <input
                id="tracking-number"
                name="trackingNumber"
                value={trackingNumber}
                onChange={(event) => setTrackingNumber(event.target.value)}
                placeholder="Leave blank to generate"
              />
            </div>
            <div className="form-field">
              <label htmlFor="courier-name">Courier</label>
              <input
                id="courier-name"
                name="courierName"
                value={courierName}
                onChange={(event) => setCourierName(event.target.value)}
                placeholder="Amazon, Blue Dart…"
              />
            </div>
            <div className="form-field">
              <label htmlFor="sender-name">Sender</label>
              <input
                id="sender-name"
                name="senderName"
                value={senderName}
                onChange={(event) => setSenderName(event.target.value)}
                placeholder="Sender name"
              />
            </div>
            <div className="form-field">
              <label htmlFor="storage-location">Storage location</label>
              <input
                id="storage-location"
                name="storageLocation"
                value={storageLocation}
                onChange={(event) => setStorageLocation(event.target.value)}
                placeholder="Shelf A1"
              />
            </div>
            <div className="form-field">
              <label htmlFor="parcel-description">Parcel description</label>
              <input
                id="parcel-description"
                name="parcelDescription"
                value={parcelDescription}
                onChange={(event) => setParcelDescription(event.target.value)}
                placeholder="Small package"
              />
            </div>
          </div>
          <button type="submit" className="primary-button">
            <Plus size={17} />
            Register Parcel
          </button>
        </form>
      </article>

      <article className="panel table-panel">
        {filtered.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Tracking Number</th>
                  <th>Resident</th>
                  <th>Apartment</th>
                  <th>Courier</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map((parcel) => (
                  <tr key={parcel.id}>
                    <td><strong>{parcel.trackingNumber}</strong></td>
                    <td>{parcel.receiverName || "—"}</td>
                    <td>{parcel.apartmentNumber || "—"}</td>
                    <td>{parcel.courierName || "—"}</td>
                    <td><StatusBadge status={parcel.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState title="No parcels found" description="Adjust the search or wait for new parcels." />
        )}
      </article>
    </section>
  );
}

function OrganizationResidents({ user }) {
  const [residents, setResidents] = useState([]);
  useEffect(() => {
    api.get(`/api/users/organization/${user.organizationId}`)
      .then(({ data }) =>
        setResidents(data.filter((resident) =>
          resident.role?.toUpperCase() === "RESIDENT",
        )),
      )
      .catch(() => setResidents([]));
  }, [user.organizationId]);

  return (
    <section className="page-stack">
      <div className="page-heading">
        <div>
          <p>Organization</p>
          <h2>Residents</h2>
        </div>
      </div>
      <article className="panel table-panel">
        {residents.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Resident</th>
                  <th>Email</th>
                  <th>Phone</th>
                  <th>Apartment</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {residents.map((resident) => (
                  <tr key={resident.id}>
                    <td><strong>{resident.fullName}</strong></td>
                    <td>{resident.email}</td>
                    <td>{resident.phone}</td>
                    <td>{resident.apartmentNumber || "—"}</td>
                    <td><StatusBadge status={resident.status} /></td>
                </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState title="No residents" description="Registered residents will appear here." />
        )}
      </article>
    </section>
  );
}

function OrganizationSchedule({ user }) {
  const [availabilities, setAvailabilities] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [date, setDate] = useState("");
  const [startTime, setStartTime] = useState("");
  const [endTime, setEndTime] = useState("");
  const [capacity, setCapacity] = useState("5");
  const [message, setMessage] = useState("");

  useEffect(() => {
    Promise.all([
      api.get(`/api/delivery-slots/availability/organization/${user.organizationId}`),
      api.get(`/api/delivery-slots/organization/${user.organizationId}`),
    ]).then(([availabilityResponse, bookingResponse]) => {
      setAvailabilities(availabilityResponse.data);
      setBookings(bookingResponse.data);
    }).catch(() => {
      setAvailabilities([]);
      setBookings([]);
    });
  }, [user.organizationId]);

  const configureAvailability = async (event) => {
    event.preventDefault();
    setMessage("");
    try {
      await api.post(
        `/api/delivery-slots/availability/organization/${user.organizationId}`,
        null,
        {
          params: {
            deliveryDate: date,
            startTime,
            endTime,
            capacity,
          },
        },
      );
      setMessage("Availability window added.");
      setDate("");
      setStartTime("");
      setEndTime("");
      const [availabilityResponse, bookingResponse] = await Promise.all([
        api.get(`/api/delivery-slots/availability/organization/${user.organizationId}`),
        api.get(`/api/delivery-slots/organization/${user.organizationId}`),
      ]);
      setAvailabilities(availabilityResponse.data);
      setBookings(bookingResponse.data);
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not add availability.");
    }
  };

  const deactivateAvailability = async (availabilityId) => {
    if (!window.confirm("Deactivate this availability window?")) return;
    try {
      await api.delete(
        `/api/delivery-slots/availability/organization/${user.organizationId}/${availabilityId}`,
      );
      setAvailabilities((current) =>
        current.filter((item) => item.id !== availabilityId),
      );
    } catch (error) {
      setMessage(error.response?.data?.message || "Could not deactivate window.");
    }
  };

  return (
    <div className="schedule-layout">
      <section className="panel schedule-form-panel">
        <div className="panel-heading">
          <div>
            <p>Capacity</p>
            <h2>Add availability</h2>
          </div>
        </div>
        {message && <div className="inline-message" aria-live="polite">{message}</div>}
        <form onSubmit={configureAvailability}>
          <div className="form-grid">
            <div className="form-field">
              <label htmlFor="availability-date">Delivery date</label>
              <input
                id="availability-date"
                name="availabilityDate"
                type="date"
                value={date}
                min={new Date().toISOString().slice(0, 10)}
                onChange={(event) => setDate(event.target.value)}
                required
              />
            </div>
            <div className="form-field">
              <label htmlFor="start-time">Start time</label>
              <input
                id="start-time"
                name="startTime"
                type="time"
                value={startTime}
                onChange={(event) => setStartTime(event.target.value)}
                required
              />
            </div>
            <div className="form-field">
              <label htmlFor="end-time">End time</label>
              <input
                id="end-time"
                name="endTime"
                type="time"
                value={endTime}
                onChange={(event) => setEndTime(event.target.value)}
                required
              />
            </div>
            <div className="form-field">
              <label htmlFor="capacity">Maximum capacity</label>
              <input
                id="capacity"
                name="capacity"
                type="number"
                min="1"
                value={capacity}
                onChange={(event) => setCapacity(event.target.value)}
                required
              />
            </div>
          </div>
          <button type="submit" className="primary-button">
            <Plus size={17} />
            Add Window
          </button>
        </form>
      </section>

      <section className="panel booking-list-panel">
        <div className="panel-heading">
          <div>
            <p>Organization schedule</p>
            <h2>Availability windows</h2>
          </div>
        </div>
        {availabilities.length ? (
          <div className="booking-list">
            {availabilities.map((item) => (
              <article className="booking-card" key={item.id}>
                <div className="booking-date">
                  <strong>{item.deliveryDate?.slice(8, 10)}</strong>
                  <span>{item.deliveryDate ? formatDate(item.deliveryDate).split(" ").slice(1).join(" ") : ""}</span>
                </div>
                <div className="booking-copy">
                  <strong>Time Window</strong>
                  <span>{formatTime(item.startTime)} – {formatTime(item.endTime)}</span>
                </div>
                <span className="capacity-badge">{item.capacity} capacity</span>
                <button
                  type="button"
                  className="text-danger"
                  onClick={() => deactivateAvailability(item.id)}
                >
                  Deactivate
                </button>
              </article>
            ))}
          </div>
        ) : (
          <EmptyState
            title="No availability configured"
            description="Add a date and time window for residents to book."
          />
        )}
      </section>

      <section className="panel booking-table-panel">
        <div className="panel-heading">
          <div>
            <p>Today and upcoming</p>
            <h2>Resident handovers</h2>
          </div>
        </div>
        {bookings.length ? (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Time</th>
                  <th>Resident</th>
                  <th>Parcel</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {bookings.map((booking) => (
                  <tr key={booking.id}>
                    <td>{formatDate(booking.deliveryDate)}</td>
                    <td>{formatTime(booking.startTime)} – {formatTime(booking.endTime)}</td>
                    <td>{booking.resident?.fullName || "—"}</td>
                    <td>{booking.parcel?.trackingNumber || "—"}</td>
                    <td><StatusBadge status={booking.status} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <EmptyState
            title="No handovers scheduled"
            description="Resident bookings will appear here."
          />
        )}
      </section>
    </div>
  );
}

function CourierDashboard() {
  return (
    <div className="page-stack">
      <section className="organization-hero">
        <div>
          <p>Courier workspace</p>
          <h2>Delivery operations</h2>
          <span>Assigned deliveries and handover history will appear here.</span>
        </div>
      </section>
      <EmptyState
        title="Courier assignments unavailable"
        description="Courier assignment APIs are not yet configured for this account."
      />
    </div>
  );
}

function App() {
  const [user, setUser] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem("arrivo_user"));
    } catch {
      return null;
    }
  });
  const [activeTab, setActiveTab] = useState("overview");

  const handleLogin = (session) => {
    localStorage.setItem("arrivo_token", session.token);
    localStorage.setItem("arrivo_user", JSON.stringify(session));
    setUser(session);
  };

  const handleLogout = () => {
    localStorage.removeItem("arrivo_token");
    localStorage.removeItem("arrivo_user");
    setUser(null);
  };

  if (!user) {
    return <LoginPage onLogin={handleLogin} />;
  }

  const role = (user.role || "").toUpperCase();
  const isResident = role === "RESIDENT";
  const isCourier = role === "COURIER";
  const isOrganization =
    role === "ORGANIZATION" || role === "ADMIN";

  let content;
  if (isResident) {
    if (activeTab === "parcels") content = <ResidentParcels user={user} />;
    else if (activeTab === "schedule") content = <ResidentSchedule user={user} />;
    else if (activeTab === "history") content = <ResidentHistory user={user} />;
    else content = <ResidentOverview user={user} setActiveTab={setActiveTab} />;
  } else if (isCourier) {
    content = <CourierDashboard user={user} />;
  } else if (isOrganization) {
    if (activeTab === "parcels") content = <OrganizationParcels user={user} />;
    else if (activeTab === "residents") content = <OrganizationResidents user={user} />;
    else if (activeTab === "schedule") content = <OrganizationSchedule user={user} />;
    else content = <OrganizationOverview user={user} setActiveTab={setActiveTab} />;
  } else {
    content = (
      <EmptyState
        title="Workspace unavailable"
        description="This account does not have a supported Arrivo role."
      />
    );
  }

  return (
    <DashboardLayout
      role={role}
      activeTab={activeTab}
      setActiveTab={setActiveTab}
      onLogout={handleLogout}
      userName={user.fullName}
    >
      {content}
    </DashboardLayout>
  );
}

export default App;
