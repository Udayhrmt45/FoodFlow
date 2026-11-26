import { createContext, useContext, useState, useEffect, type ReactNode, type FC } from 'react';
import type { User, UserRole } from '../types';
import { authApi } from '../api/authApi';
import type { LoginResponse } from '../types/api';

interface AuthContextType {
  user: User | null;
  role: UserRole | null;
  accessToken: string | null;
  userGuid: string | null;
  isAuthenticated: boolean;
  login: (email: string, password: string) => Promise<User>;
  logout: () => Promise<void>;
  setDirectAuth: (user: User, token: string) => void;
  updateCurrentUser: (userData: Partial<User>) => void;
}

export const AuthContext = createContext<AuthContextType>({} as AuthContextType);

export const AuthProvider: FC<{ children: ReactNode }> = ({ children }) => {
  const [accessToken, setAccessToken] = useState<string | null>(() => {
    return localStorage.getItem('accessToken') || localStorage.getItem('auth_token');
  });

  const [userGuid, setUserGuid] = useState<string | null>(() => {
    return localStorage.getItem('userGuid');
  });

  const [role, setRole] = useState<UserRole | null>(() => {
    return (localStorage.getItem('role') as UserRole) || null;
  });

  const [user, setUser] = useState<User | null>(() => {
    const saved = localStorage.getItem('user') || localStorage.getItem('app_user');
    if (saved) {
      try {
        return JSON.parse(saved);
      } catch (e) {
        return null;
      }
    }
    return null;
  });

  // Handle unauthorized event dispatched by Axios 401 interceptor
  useEffect(() => {
    const handleUnauthorized = () => {
      setAccessToken(null);
      setUserGuid(null);
      setRole(null);
      setUser(null);
    };

    window.addEventListener('auth:unauthorized', handleUnauthorized);
    return () => {
      window.removeEventListener('auth:unauthorized', handleUnauthorized);
    };
  }, []);

  const login = async (email: string, password: string): Promise<User> => {
    const response = await authApi.login({ email, password });
    
    if (!response.success || !response.data) {
      throw new Error(response.message || 'Login failed');
    }

    const data: LoginResponse = response.data;
    const token = data.token;
    const userRole = data.role as UserRole;

    const userObj: User = {
      userGuid: data.userGuid,
      name: data.name,
      email: data.email,
      phone: data.phone,
      role: userRole,
    };

    // Store auth credentials in localStorage
    localStorage.setItem('accessToken', token);
    localStorage.setItem('auth_token', token);
    localStorage.setItem('userGuid', data.userGuid);
    localStorage.setItem('role', userRole);
    localStorage.setItem('user', JSON.stringify(userObj));
    localStorage.setItem('app_user', JSON.stringify(userObj));

    // Update state
    setAccessToken(token);
    setUserGuid(data.userGuid);
    setRole(userRole);
    setUser(userObj);

    return userObj;
  };

  const logout = async (): Promise<void> => {
    try {
      await authApi.logout();
    } catch (error) {
      console.warn('Backend logout failed, proceeding with local cleanup', error);
    } finally {
      // Clear localStorage
      localStorage.removeItem('accessToken');
      localStorage.removeItem('auth_token');
      localStorage.removeItem('userGuid');
      localStorage.removeItem('role');
      localStorage.removeItem('user');
      localStorage.removeItem('app_user');

      // Clear state
      setAccessToken(null);
      setUserGuid(null);
      setRole(null);
      setUser(null);
    }
  };

  // Helper for direct session establishment (retained while RestaurantLoginPage uses it after real backend authentication)
  const setDirectAuth = (newUser: User, token: string) => {
    localStorage.setItem('accessToken', token);
    localStorage.setItem('auth_token', token);
    localStorage.setItem('userGuid', newUser.userGuid);
    localStorage.setItem('role', newUser.role);
    localStorage.setItem('user', JSON.stringify(newUser));
    localStorage.setItem('app_user', JSON.stringify(newUser));

    setAccessToken(token);
    setUserGuid(newUser.userGuid);
    setRole(newUser.role);
    setUser(newUser);
  };

  const updateCurrentUser = (userData: Partial<User>) => {
    setUser((prev) => {
      if (!prev) return null;
      const updated = { ...prev, ...userData };
      localStorage.setItem('accessToken', accessToken || '');
      localStorage.setItem('auth_token', accessToken || '');
      localStorage.setItem('user', JSON.stringify(updated));
      localStorage.setItem('app_user', JSON.stringify(updated));
      return updated;
    });
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        role,
        accessToken,
        userGuid,
        isAuthenticated: !!accessToken && !!user,
        login,
        logout,
        setDirectAuth,
        updateCurrentUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
