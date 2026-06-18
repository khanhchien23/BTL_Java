/**
 * Medical Appointment Booking System
 * Main JavaScript - Backend API & Interactions
 */

(function () {
  "use strict";

  // Base URL of the Java REST API
  const API_BASE_URL = "http://localhost:8080/api";

  // ===== DATA STORE (Dynamically populated from Backend) =====
  window.AppData = {
    specialties: [],
    doctors: [],
    appointments: [],
    timeSlots: [
      "07:30", "08:00", "08:30", "09:00", "09:30",
      "10:00", "10:30", "11:00", "13:00", "13:30",
      "14:00", "14:30", "15:00", "15:30", "16:00"
    ],
    // Current user dynamically loaded from localStorage
    currentUser: (function() {
      try {
        var stored = localStorage.getItem("currentUser");
        return stored ? JSON.parse(stored) : null;
      } catch (e) {
        console.warn("Không thể truy cập localStorage (thường gặp khi mở file:// trực tiếp). Hãy truy cập qua http://localhost:8080/login.html để lưu phiên đăng nhập.", e);
        return null;
      }
    })()
  };

  // Status mapping
  const statusTextMap = {
    pending: "Chờ xác nhận",
    confirmed: "Đã xác nhận",
    completed: "Đã khám",
    cancelled: "Đã hủy"
  };

  const statusBadgeMap = {
    pending: "badge-pending",
    confirmed: "badge-confirmed",
    completed: "badge-completed",
    cancelled: "badge-cancelled"
  };

  // Helper flags
  let dataLoaded = false;
  const readyCallbacks = [];

  // ===== UTILITY & API FUNCTIONS =====
  window.AppUtils = {
    // API URL constant for pages to use
    API_BASE_URL: API_BASE_URL,

    // Format date
    formatDate: function (dateStr) {
      if (!dateStr) return '';
      // If date is already dd/MM/yyyy
      if (dateStr.indexOf('/') > -1) return dateStr;
      
      var d = new Date(dateStr);
      if (isNaN(d.getTime())) return dateStr;
      return d.getDate().toString().padStart(2, '0') + '/' +
        (d.getMonth() + 1).toString().padStart(2, '0') + '/' +
        d.getFullYear();
    },

    // Get status text in Vietnamese
    getStatusText: function (status) {
      return statusTextMap[status] || status;
    },

    // Get status badge class
    getStatusBadge: function (status) {
      return statusBadgeMap[status] || "";
    },

    // Show toast notification
    showToast: function (message, type) {
      type = type || 'success';
      var colors = {
        success: '#34a853',
        error: '#ea4335',
        warning: '#fbbc04',
        info: '#4285f4'
      };
      var icons = {
        success: 'fas fa-check-circle',
        error: 'fas fa-times-circle',
        warning: 'fas fa-exclamation-triangle',
        info: 'fas fa-info-circle'
      };

      var toast = document.createElement('div');
      toast.style.cssText = 'position:fixed;top:24px;right:24px;z-index:9999;background:' + colors[type] + ';color:#fff;padding:16px 24px;border-radius:12px;box-shadow:0 8px 30px rgba(0,0,0,0.2);display:flex;align-items:center;gap:12px;font-family:Inter,sans-serif;font-size:14px;font-weight:500;animation:slideInRight 0.4s ease;max-width:400px;';
      toast.innerHTML = '<i class="' + icons[type] + '"></i><span>' + message + '</span>';
      document.body.appendChild(toast);

      setTimeout(function () {
        toast.style.opacity = '0';
        toast.style.transform = 'translateX(100px)';
        toast.style.transition = 'all 0.3s ease';
        setTimeout(function () { toast.remove(); }, 300);
      }, 3000);
    },

    // Register a callback to be fired when AppData (specialties & doctors) is loaded
    onReady: function(callback) {
      if (dataLoaded) {
        callback();
      } else {
        readyCallbacks.push(callback);
      }
    },

    // Fetch Specialties and Doctors from backend
    loadInitialData: function() {
      // Fetch specialties and doctors first because they are needed for rendering
      return Promise.all([
        fetch(API_BASE_URL + "/specialties").then(r => r.json()),
        fetch(API_BASE_URL + "/doctors").then(r => r.json())
      ]).then(([specs, docs]) => {
        window.AppData.specialties = specs;
        window.AppData.doctors = docs;
      }).catch(err => {
        console.error("Lỗi kết nối Backend API. Đang dùng dữ liệu trống. Hãy chắc chắn Spring Boot đã chạy ở cổng 8080.", err);
      }).finally(() => {
        dataLoaded = true;
        // Fire ready callbacks
        readyCallbacks.forEach(cb => cb());
        // Dispatch document event
        document.dispatchEvent(new CustomEvent('appDataReady'));
      });
    },

    // Fetch all appointments from backend
    loadAppointments: function() {
      return fetch(API_BASE_URL + "/appointments")
        .then(r => r.json())
        .then(data => {
          window.AppData.appointments = data;
          return data;
        });
    },

    // Fetch patient personal appointments
    loadPatientAppointments: function(patientId) {
      return fetch(API_BASE_URL + "/appointments/patient/" + patientId)
        .then(r => r.json());
    },

    // Create a new appointment
    submitBooking: function(bookingData) {
      return fetch(API_BASE_URL + "/appointments", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(bookingData)
      }).then(r => {
        if (!r.ok) throw new Error("Server error");
        return r.json();
      });
    },

    // Cancel appointment (PUT status to cancelled)
    cancelAppointment: function (id, callback) {
      if (confirm('Bạn có chắc muốn hủy lịch hẹn #' + String(id).padStart(4, '0') + '?')) {
        fetch(API_BASE_URL + "/appointments/" + id + "/status", {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ status: "cancelled" })
        }).then(r => {
          if (r.ok) {
            AppUtils.showToast('Đã hủy lịch hẹn #' + String(id).padStart(4, '0'), 'warning');
            if (callback) callback();
          } else {
            AppUtils.showToast('Không thể hủy lịch hẹn', 'error');
          }
        }).catch(err => {
          console.error("Lỗi:", err);
          AppUtils.showToast('Lỗi kết nối', 'error');
        });
      }
    },

    // Confirm appointment (PUT status to confirmed)
    confirmAppointment: function (id, callback) {
      fetch(API_BASE_URL + "/appointments/" + id + "/status", {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ status: "confirmed" })
      }).then(r => {
        if (r.ok) {
          AppUtils.showToast('Đã xác nhận lịch hẹn #' + String(id).padStart(4, '0'), 'success');
          if (callback) callback();
        } else {
          AppUtils.showToast('Không thể xác nhận lịch hẹn', 'error');
        }
      }).catch(err => {
        console.error("Lỗi:", err);
        AppUtils.showToast('Lỗi kết nối', 'error');
      });
    },

    // Delete appointment (DELETE)
    deleteAppointment: function (id, callback) {
      if (confirm('Xóa lịch hẹn #' + String(id).padStart(4, '0') + '?')) {
        fetch(API_BASE_URL + "/appointments/" + id, {
          method: "DELETE"
        }).then(r => {
          if (r.ok) {
            AppUtils.showToast('Đã xóa lịch hẹn', 'error');
            if (callback) callback();
          } else {
            AppUtils.showToast('Không thể xóa lịch hẹn', 'error');
          }
        }).catch(err => {
          console.error("Lỗi:", err);
          AppUtils.showToast('Lỗi kết nối', 'error');
        });
      }
    },

    // Search doctors
    searchDoctors: function (keyword, specialtyId) {
      let url = API_BASE_URL + "/doctors/search?";
      if (keyword) url += "keyword=" + encodeURIComponent(keyword) + "&";
      if (specialtyId) url += "specialtyId=" + specialtyId;
      return fetch(url).then(r => r.json());
    },

    // Get booked times
    getBookedTimes: function (doctorId, date) {
      if (!doctorId || !date) return Promise.resolve([]);
      let url = API_BASE_URL + "/appointments/booked-times?doctorId=" + doctorId + "&date=" + encodeURIComponent(date);
      return fetch(url).then(r => r.json());
    },

    // Authentication API - Login
    login: function (email, password) {
      return fetch(API_BASE_URL + "/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ email: email, password: password })
      }).then(r => {
        if (!r.ok) {
          return r.json().then(err => { throw new Error(err.message || "Đăng nhập thất bại"); });
        }
        return r.json();
      }).then(user => {
        // Save to localStorage
        try {
          localStorage.setItem("currentUser", JSON.stringify(user));
        } catch (e) {
          console.warn("Không thể ghi vào localStorage: ", e);
        }
        window.AppData.currentUser = user;
        
        // Redirect based on role
        if (user.role === 'ADMIN') {
          window.location = "admin-dashboard.html";
        } else if (user.role === 'DOCTOR') {
          window.location = "doctor-dashboard.html";
        } else {
          window.location = "index.html";
        }
        return user;
      });
    },

    // Authentication API - Register
    register: function (fullName, phone, email, password) {
      return fetch(API_BASE_URL + "/auth/register", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          fullName: fullName,
          phone: phone,
          email: email,
          password: password
        })
      }).then(r => {
        if (!r.ok) {
          return r.json().then(err => { throw new Error(err.message || "Đăng ký thất bại"); });
        }
        return r.json();
      });
    },

    // Authentication API - Logout
    logout: function () {
      try {
        localStorage.removeItem("currentUser");
      } catch (e) {
        console.warn("Không thể xóa localStorage: ", e);
      }
      window.AppData.currentUser = null;
      window.location = "login.html";
    },

    // Update Profile
    updateProfile: function (id, fullName, email, phone, password) {
      return fetch(API_BASE_URL + "/patients/" + id, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          fullName: fullName,
          email: email,
          phone: phone,
          password: password
        })
      }).then(r => {
        if (!r.ok) {
          return r.text().then(text => { throw new Error(text || "Cập nhật thất bại"); });
        }
        return r.json();
      }).then(user => {
        // Update local storage if it's the current user
        var current = window.AppData.currentUser;
        if (current && current.id === user.id) {
            current.fullName = user.fullName;
            current.email = user.email;
            current.phone = user.phone;
            try {
              localStorage.setItem("currentUser", JSON.stringify(current));
            } catch(e) {}
        }
        return user;
      });
    },

    // Dashboard Stats
    getDashboardStats: function() {
      return fetch(API_BASE_URL + "/stats/dashboard").then(r => r.json());
    },

    // User Account Management
    getAllUsers: function() {
      return fetch(API_BASE_URL + "/admin/users").then(r => r.json());
    },
    createUser: function(payload) {
      return fetch(API_BASE_URL + "/admin/users", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      }).then(r => {
        if (!r.ok) return r.text().then(t => { throw new Error(t); });
        return r.json();
      });
    },
    updateUser: function(role, id, payload) {
      return fetch(API_BASE_URL + "/admin/users/" + role + "/" + id, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      }).then(r => {
        if (!r.ok) return r.text().then(t => { throw new Error(t); });
        return r.json();
      });
    },
    deleteUser: function(role, id) {
      return fetch(API_BASE_URL + "/admin/users/" + role + "/" + id, {
        method: "DELETE"
      }).then(r => {
        if (!r.ok) return r.text().then(t => { throw new Error(t); });
        return r.text();
      });
    },

    // Dynamic Role-based Navbar rendering
    renderNavbar: function () {
      var navUl = document.querySelector('.navbar-nav');
      if (!navUl) return;

      var currentUser = window.AppData.currentUser;
      var currentPage = window.location.pathname.split('/').pop() || 'index.html';
      var html = '';

      // Trang Chủ
      var activeClass = currentPage === 'index.html' ? 'active' : '';
      html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="index.html">Trang Chủ</a></li>';

      // Bác Sĩ
      activeClass = currentPage === 'doctors.html' ? 'active' : '';
      html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="doctors.html">Bác Sĩ</a></li>';

      if (!currentUser) {
        // Guest / Not Logged In
        activeClass = currentPage === 'booking.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="booking.html">Đặt Lịch</a></li>';

        activeClass = currentPage === 'login.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="login.html">Đăng Nhập</a></li>';
      } else if (currentUser.role === 'ADMIN') {
        // Admin user menu
        var dropdownActive = (currentPage.indexOf('admin-') > -1) ? 'active' : '';
        html += '<li class="nav-item dropdown ' + dropdownActive + '">';
        html += '  <a class="nav-link dropdown-toggle" href="#!" id="navbarDropdown" role="button" data-toggle="dropdown" aria-haspopup="true" aria-expanded="false">Danh Mục Admin</a>';
        html += '  <ul class="dropdown-menu" aria-labelledby="navbarDropdown">';
        html += '    <li><a class="dropdown-item" href="admin-dashboard.html">Admin - Dashboard</a></li>';
        html += '    <li><a class="dropdown-item" href="admin-appointments.html">Admin - Lịch Khám</a></li>';
        html += '    <li><a class="dropdown-item" href="admin-doctors.html">Admin - Bác Sĩ</a></li>';
        html += '    <li><a class="dropdown-item" href="admin-specialties.html">Admin - Chuyên Khoa</a></li>';
        html += '    <li><a class="dropdown-item" href="admin-users.html">Admin - Tài Khoản</a></li>';
        html += '  </ul>';
        html += '</li>';

        html += '<li class="nav-item"><a class="nav-link" href="#!" onclick="AppUtils.logout()"><i class="fas fa-sign-out-alt mr-1"></i>Đăng Xuất (' + currentUser.fullName + ')</a></li>';
      } else if (currentUser.role === 'DOCTOR') {
        // Doctor user menu
        activeClass = currentPage === 'doctor-dashboard.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="doctor-dashboard.html">Dashboard Bác Sĩ</a></li>';
        html += '<li class="nav-item"><a class="nav-link" href="#!" onclick="AppUtils.logout()"><i class="fas fa-sign-out-alt mr-1"></i>Đăng Xuất (' + currentUser.fullName + ')</a></li>';
      } else {
        // Patient user menu
        activeClass = currentPage === 'booking.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="booking.html">Đặt Lịch</a></li>';

        activeClass = currentPage === 'my-appointments.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="my-appointments.html">Lịch Khám Của Tôi</a></li>';

        activeClass = currentPage === 'profile.html' ? 'active' : '';
        html += '<li class="nav-item ' + activeClass + '"><a class="nav-link" href="profile.html">Hồ sơ của tôi</a></li>';

        html += '<li class="nav-item"><a class="nav-link" href="#!" onclick="AppUtils.logout()"><i class="fas fa-sign-out-alt mr-1"></i>Đăng Xuất (' + currentUser.fullName + ')</a></li>';
      }

      navUl.innerHTML = html;
    },

    // Authorization Guard
    checkAuth: function () {
      var currentUser = window.AppData.currentUser;
      var currentPage = window.location.pathname.split('/').pop() || 'index.html';

      var isAdminPage = currentPage.indexOf('admin-') > -1;
      var isDoctorPage = currentPage === 'doctor-dashboard.html';
      var isPatientPage = currentPage === 'my-appointments.html' || currentPage === 'profile.html';

      if (isAdminPage) {
        if (!currentUser) {
          window.location = 'login.html';
          return false;
        }
        if (currentUser.role !== 'ADMIN') {
          alert('Bạn không có quyền truy cập trang này!');
          window.location = 'index.html';
          return false;
        }
      }

      if (isDoctorPage) {
        if (!currentUser) {
          window.location = 'login.html';
          return false;
        }
        if (currentUser.role !== 'DOCTOR') {
          alert('Bạn không có quyền truy cập trang này!');
          window.location = 'index.html';
          return false;
        }
      }

      if (isPatientPage) {
        if (!currentUser) {
          window.location = 'login.html';
          return false;
        }
      }
      return true;
    }
  };

  // ===== ANIMATIONS ON SCROLL =====
  function animateOnScroll() {
    var elements = document.querySelectorAll('.fade-in');
    var observer = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) {
          entry.target.style.opacity = '1';
          entry.target.style.transform = 'translateY(0)';
        }
      });
    }, { threshold: 0.1 });

    elements.forEach(function (el) {
      el.style.opacity = '0';
      el.style.transform = 'translateY(20px)';
      el.style.transition = 'all 0.6s ease';
      observer.observe(el);
    });
  }

  // ===== NAVBAR SCROLL EFFECT =====
  window.addEventListener('scroll', function () {
    var navbar = document.querySelector('.navbar-main');
    if (navbar) {
      if (window.scrollY > 50) {
        navbar.style.boxShadow = '0 4px 20px rgba(0,0,0,0.1)';
      } else {
        navbar.style.boxShadow = '0 1px 3px rgba(0,0,0,0.08)';
      }
    }
  });

  // ===== CHECK AUTH FIRST =====
  var isAuthorized = AppUtils.checkAuth();

  // ===== INIT DATA ON SCRIPT LOAD =====
  if (isAuthorized) {
    AppUtils.loadInitialData();
  }

  // ===== INIT ON DOM READY OR IMMEDIATELY IF ALREADY LOADED =====
  function initApp() {
    if (isAuthorized) {
      animateOnScroll();
      AppUtils.renderNavbar();
    }
  }

  if (document.readyState !== 'loading') {
    initApp();
  } else {
    document.addEventListener('DOMContentLoaded', initApp);
  }

})();
