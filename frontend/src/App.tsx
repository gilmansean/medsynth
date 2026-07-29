import React from 'react';
import {BrowserRouter, Route, Routes} from 'react-router-dom';
import NavBar from './components/NavBarComponent';
import Dashboard from './pages/DashboardOverview';
import PatientSearch from './pages/PatientSearch';
import PatientDetail from './pages/PatientDetailPage';
import Analytics from './pages/AnalyticsPage';

const App: React.FC = () => {
    return (
        <BrowserRouter>
            <NavBar/>
            <div className="container">
                <Routes>
                    <Route path="/" element={<Dashboard/>}/>
                    <Route path="/search" element={<PatientSearch/>}/>
                    <Route path="/patient/:id" element={<PatientDetail/>}/>
                    <Route path="/stats" element={<Analytics/>}/>
                </Routes>
            </div>
        </BrowserRouter>
    );
};

export default App;
