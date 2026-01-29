import { useState, useEffect, useRef } from "react";
import { Client } from "@stomp/stompjs";

export const useSocketData = (socketId) => {
  const [isOn, setIsOn] = useState(false);
  const [socketData, setSocketData] = useState({
    socketId: socketId,
    state: false,
    voltage: 0,
    current: 0,
    power: 0,
    energy: 0,
  });
  const [history, setHistory] = useState([]);
  const stompRef = useRef(null);

  useEffect(() => {
    const fetchInitialData = async () => {
      try {
        const response = await fetch(
          `http://localhost:8080/api/sockets/${socketId}`,
        );
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        const data = await response.json();
        setSocketData(data);
        setIsOn(data.state);
      } catch (error) {
        console.error("Error fetching initial socket data:", error);
      }
    };
    fetchInitialData();
  }, [socketId]);

  useEffect(() => {
    const client = new Client({
      brokerURL: "ws://localhost:8080/ws",
      reconnectDelay: 2000,
      onConnect: () => {
        client.subscribe(`/topic/sockets/${socketId}`, (message) => {
          try {
            const data = JSON.parse(message.body);

            setSocketData(data);
            setIsOn(data.state);

            if (data.state) {
              setHistory((prev) => {
                const newPoint = {
                  time: new Date().toLocaleTimeString().slice(-5),
                  voltage: data.voltage,
                  current: data.current,
                  power: data.power,
                  energy: data.energy,
                };
                return [...prev.slice(-19), newPoint];
              });
            }
          } catch (error) {
            console.error("Error subscribing to WebSocket:", error);
          }
        });
      },
      onStompError: (error) => {
        console.error("WebSocket error:", error);
      },
    });

    client.activate();
    stompRef.current = client;

    return () => {
      client.deactivate();
      stompRef.current = null;
    };
  }, [socketId]);

  const handleClick = async () => {
    const next = !isOn;
    setIsOn(next);

    try {
      await fetch("http://localhost:8080/api/commands/execute", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          socketId,
          commandType: "TURN",
          commandValue: next ? "ON" : "OFF",
        }),
      });
    } catch (error) {
      setIsOn(!next);
      console.error("Command failed:", error);
    }
  };

  return { isOn, socketData, history, handleClick };
};
