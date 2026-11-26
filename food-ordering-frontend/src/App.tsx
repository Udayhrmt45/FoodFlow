import { BrowserRouter } from 'react-router-dom';
import styled from 'styled-components';
import { AuthProvider } from './context/AuthContext';
import { AppProvider } from './context/AppContext';
import { GlobalStyles } from './styles/GlobalStyles';
import { Header } from './components/common/Header';
import { Footer } from './components/common/Footer';
import { AppRoutes } from './routes/AppRoutes';

const AppLayout = styled.div`
  display: flex;
  flex-direction: column;
  min-height: 100vh;
`;

const MainContent = styled.main`
  flex: 1;
  display: flex;
  flex-direction: column;
`;

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppProvider>
          <GlobalStyles />
          <AppLayout>
            <Header />
            <MainContent>
              <AppRoutes />
            </MainContent>
            <Footer />
          </AppLayout>
        </AppProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
