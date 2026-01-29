import { useSocketData } from './hooks/useSocketData';
import MetricCard from './components/MetricCard';
import './App.css';

export default function App() {
  const SOCKET_ID = "socket-001";
  const { isOn, socketData, history, handleClick } = useSocketData(SOCKET_ID);

  return (
    <div className="page-container">
      <div className="content-container">
        <p className="header">Smart Socket - {SOCKET_ID}</p>
        <hr className="divider" />

        <div className="status-container">
          <span className="status">Status: </span>
          <span className={`status-type ${isOn ? "on" : "off"}`}>
            {isOn ? "ON" : "OFF"}
          </span>
        </div>

        <button
          className={`power-button ${isOn ? "on" : "off"}`}
          onClick={handleClick}
        >
          {isOn ? "ON" : "OFF"}
        </button>

        <div className="metrics-grid">
          <MetricCard
            label="Voltage" value={socketData.voltage} unit="V"
            history={history} dataKey="voltage" color="#f1c40f" disabled={!isOn}
          />
          <MetricCard
            label="Current" value={socketData.current} unit="A"
            history={history} dataKey="current" color="#3498db" disabled={!isOn}
          />
          <MetricCard
            label="Power" value={socketData.power} unit="W"
            history={history} dataKey="power" color="#e74c3c" disabled={!isOn}
          />
          <MetricCard
            label="Energy" value={socketData.energy} unit="kWh"
            history={history} dataKey="energy" color="#2ecc71" disabled={!isOn}
          />
        </div>
      </div>
    </div>
  );
}
