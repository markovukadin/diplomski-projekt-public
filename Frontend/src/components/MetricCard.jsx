import { LineChart, Line, ResponsiveContainer, YAxis } from 'recharts';

function MetricGraph({ data, dataKey, color, disabled }) {
  return (
    <div className="graph-container" style={{ opacity: disabled ? 0.2 : 1 }}>
      <ResponsiveContainer width="100%" height="100%">
        <LineChart data={data}>
          <YAxis hide domain={['auto', 'auto']} />
          <Line
            type="monotone"
            dataKey={dataKey}
            stroke={color}
            strokeWidth={2}
            dot={false}
            isAnimationActive={false}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}

export default function MetricCard({ label, value, unit, history, dataKey, color, disabled }) {
  return (
    <div className={`metric-card ${disabled ? 'disabled' : ''}`}>
      <div className="metric-label">{label}</div>
      <div className="metric-value">
        {disabled ? "--" : value} <span className="metric-unit">{unit}</span>
      </div>
      <MetricGraph
        data={history}
        dataKey={dataKey}
        color={color}
        disabled={disabled}
      />
    </div>
  );
}
