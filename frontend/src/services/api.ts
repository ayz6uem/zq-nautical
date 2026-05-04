import axios, { AxiosInstance, AxiosRequestConfig } from 'axios';

const API_BASE_URL = '/api';

interface TokenPayload {
  username: string;
  roles: string[];
}

class ApiService {
  private instance: AxiosInstance;

  constructor() {
    this.instance = axios.create({
      baseURL: API_BASE_URL,
      timeout: 30000,
      headers: {
        'Content-Type': 'application/json',
      },
    });

    this.instance.interceptors.request.use(
      (config) => {
        const token = localStorage.getItem('token');
        if (token) {
          config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
      },
      (error) => Promise.reject(error)
    );

    this.instance.interceptors.response.use(
      (response) => response,
      (error) => {
        if (error.response?.status === 401) {
          localStorage.removeItem('token');
          localStorage.removeItem('username');
          window.location.reload();
        }
        return Promise.reject(error);
      }
    );
  }

  public get axios() {
    return this.instance;
  }
}

export const apiService = new ApiService();

export const authApi = {
  login: async (username: string, password: string) => {
    const response = await apiService.axios.post('/auth/login', { username, password });
    return response.data;
  },
};

export const vesselApi = {
  getList: async (params?: any) => {
    const response = await apiService.axios.get('/vessels', { params });
    return response.data;
  },
  getById: async (id: number) => {
    const response = await apiService.axios.get(`/vessels/${id}`);
    return response.data;
  },
  getPosition: async (id: number) => {
    const response = await apiService.axios.get(`/vessels/${id}/position`);
    return response.data;
  },
  getTrack: async (id: number) => {
    const response = await apiService.axios.get(`/vessels/${id}/track`);
    return response.data;
  },
  create: async (data: any) => {
    const response = await apiService.axios.post('/vessels', data);
    return response.data;
  },
  update: async (id: number, data: any) => {
    const response = await apiService.axios.put(`/vessels/${id}`, data);
    return response.data;
  },
  delete: async (id: number) => {
    const response = await apiService.axios.delete(`/vessels/${id}`);
    return response.data;
  },
};

export const voyageApi = {
  getList: async (params?: any) => {
    const response = await apiService.axios.get('/voyages', { params });
    return response.data;
  },
  getById: async (id: number) => {
    const response = await apiService.axios.get(`/voyages/${id}`);
    return response.data;
  },
  create: async (data: any) => {
    const response = await apiService.axios.post('/voyages', data);
    return response.data;
  },
  getLogEntries: async (id: number, params?: any) => {
    const response = await apiService.axios.get(`/voyages/${id}/log-entries`, { params });
    return response.data;
  },
  createLogEntry: async (voyageId: number, data: any) => {
    const response = await apiService.axios.post(`/voyages/${voyageId}/log-entries`, data);
    return response.data;
  },
  getPortCalls: async (id: number, params?: any) => {
    const response = await apiService.axios.get(`/voyages/${id}/port-calls`, { params });
    return response.data;
  },
  createPortCall: async (voyageId: number, data: any) => {
    const response = await apiService.axios.post(`/voyages/${voyageId}/port-calls`, data);
    return response.data;
  },
  getNoonReports: async (id: number, params?: any) => {
    const response = await apiService.axios.get(`/voyages/${id}/noon-reports`, { params });
    return response.data;
  },
  createNoonReport: async (voyageId: number, data: any) => {
    const response = await apiService.axios.post(`/voyages/${voyageId}/noon-report`, data);
    return response.data;
  },
};

export const safetyEventApi = {
  getList: async (params?: any) => {
    const response = await apiService.axios.get('/safety-events', { params });
    return response.data;
  },
  create: async (data: any) => {
    const response = await apiService.axios.post('/safety-events', data);
    return response.data;
  },
  update: async (id: number, data: any) => {
    const response = await apiService.axios.put(`/safety-events/${id}`, data);
    return response.data;
  },
};

export const crewMemberApi = {
  getByVessel: async (vesselId: number, params?: any) => {
    const response = await apiService.axios.get(`/vessels/${vesselId}/crew`, { params });
    return response.data;
  },
  getExpiringCertificates: async (days?: number) => {
    const response = await apiService.axios.get(`/crew/expiring?days=${days || 90}`);
    return response.data;
  },
  create: async (vesselId: number, data: any) => {
    const response = await apiService.axios.post(`/vessels/${vesselId}/crew`, data);
    return response.data;
  },
  update: async (vesselId: number, id: number, data: any) => {
    const response = await apiService.axios.put(`/vessels/${vesselId}/crew/${id}`, data);
    return response.data;
  },
  delete: async (vesselId: number, id: number) => {
    const response = await apiService.axios.delete(`/vessels/${vesselId}/crew/${id}`);
    return response.data;
  },
};

export const maintenanceApi = {
  getList: async (params?: any) => {
    const response = await apiService.axios.get('/maintenance', { params });
    return response.data;
  },
  create: async (data: any) => {
    const response = await apiService.axios.post('/maintenance', data);
    return response.data;
  },
  update: async (id: number, data: any) => {
    const response = await apiService.axios.put(`/maintenance/${id}`, data);
    return response.data;
  },
};

export const statisticsApi = {
  getSummary: async () => {
    const response = await apiService.axios.get('/stats');
    return response.data;
  },
  exportVoyageReport: async (voyageId: number) => {
    const response = await apiService.axios.get(`/stats/voyage/${voyageId}/export`, {
      responseType: 'blob',
    });
    return response.data;
  },
};
