import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { FaUserCircle } from "react-icons/fa";

const ProfilePage = () => {
  const navigate = useNavigate();

  const email = sessionStorage.getItem("email");
  const role = sessionStorage.getItem("role");
  const token = sessionStorage.getItem("token");

  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState(null);

  useEffect(() => {
    if (!email || !role || !token) {
      setErrorMsg("You are not logged in.");
      setLoading(false);
      return;
    }

    const fetchProfile = async () => {
      try {
        const url =
          role === "ADMIN"
            ? `http://localhost:8085/auth/admin/profile/${email}`
            : `http://localhost:8085/auth/customer/profile/${email}`;

        const response = await fetch(url, {
          method: "GET",
          headers: {
            "Content-Type": "application/json",
          },
        });

        const data = await response.json();

        if (!response.ok) {
          throw new Error(data.error || "Failed to fetch profile");
        }
        if (data.error) {
          throw new Error(data.error);
        }

        setProfile(data);
        setErrorMsg(null);
      } catch (error) {
        setErrorMsg(error.message);
        setProfile(null);
      } finally {
        setLoading(false);
      }
    };

    fetchProfile();
  }, [email, role, token]);

  const handleBack = () => {
    if (role === "ADMIN") {
      navigate("/admindashboard");
    } else {
      navigate("/");
    }
  };

  if (loading) {
    return (
      <div
        style={{
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          height: "80vh",
          fontSize: "1.2rem",
          color: "#333",
        }}
      >
        Loading profile...
      </div>
    );
  }

  if (errorMsg) {
    return (
      <div
        style={{
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          height: "80vh",
          fontSize: "1.2rem",
          color: "red",
          padding: "1rem",
          textAlign: "center",
        }}
      >
        {errorMsg}
      </div>
    );
  }

  return (
    <>
      {/* Navbar */}
      <nav
        style={{
          display: "flex",
          alignItems: "center",
          justifyContent: "flex-start",
          backgroundColor: "#111",
          color: "#fff",
          padding: "0.75rem 1.5rem",
          fontWeight: "600",
          fontSize: "1.2rem",
          position: "sticky",
          top: 0,
          zIndex: 100,
        }}
      >
        <button
          onClick={handleBack}
          style={{
            background: "#FFA700",
            border: "none",
            padding: "0.4rem 1rem",
            borderRadius: "6px",
            color: "#111",
            fontWeight: "700",
            cursor: "pointer",
            transition: "background-color 0.3s ease",
            fontSize: "15px",
          }}
        >
          ← Back
        </button>
        <div
          style={{
            flex: 1,
            textAlign: "center",
            fontSize: "1.4rem",
            marginRight: "2rem",
          }}
        >
          Your Profile
        </div>
      </nav>

      {/* Profile container */}
      <main
        style={{
          background: "#fff",
          maxWidth: "420px",
          margin: "2rem auto 3rem",
          padding: "2rem",
          borderRadius: "12px",
          boxShadow: "0 0 15px rgba(0,0,0,0.1)",
          color: "#000",
          textAlign: "center",
          display: "flex",
          flexDirection: "column",
          alignItems: "center",
        }}
      >
        <FaUserCircle style={{ color: "#FFA700", fontSize: "5rem", marginBottom: "1.5rem" }} />
        <div style={{ width: "100%", textAlign: "left" }}>
          {role === "ADMIN" ? (
            <>
              <p>
                <strong>Admin ID:</strong> {profile.adminId}
              </p>
              <p>
                <strong>Email:</strong> {profile.email}
              </p>
            </>
          ) : (
            <>
              <p>
                <strong>Customer ID:</strong> {profile.customerId}
              </p>
              <p>
                <strong>Name:</strong> {profile.name}
              </p>
              <p>
                <strong>Email:</strong> {profile.email}
              </p>
              <p>
                <strong>Address:</strong> {profile.address}
              </p>
              <p>
                <strong>Phone:</strong> {profile.phone}
              </p>
              <p>
                <strong>Aadhar:</strong> {profile.aadharNumber}
              </p>
              <p>
                <strong>Pin Code:</strong> {profile.pin_code}
              </p>
            </>
          )}
        </div>
      </main>
    </>
  );
};

export default ProfilePage;
