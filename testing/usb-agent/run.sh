#!/bin/sh
# Player command agent. Runs at BD-J start (via BDJ_DEBUG + BDJ.jar).
# Polls the Mac for a shell command, runs it, posts the output back.
#   /mnt/sda1/agent_server.txt  one line:  MAC_IP:PORT
# Everything is also written to /mnt/sda1/agent_log.txt in case the
# network does not work.
USB=${USB:-/mnt/sda1}
SERVER=${SERVER:-$(cat "$USB/agent_server.txt" 2>/dev/null)}
LOOP=${LOOP:-86400}   # 86400 x 2 s = 48 h; the loop ends early on power-off
SLEEP=${SLEEP:-2}
LOG="$USB/agent_log.txt"

if [ -z "$SERVER" ]; then
    echo "no agent_server.txt on the stick; agent idle" > "$LOG"
    exit 0
fi

echo "agent start $(date) server=$SERVER usb=$USB loop=$LOOP" > "$LOG"
{
    echo "--- network"
    ip addr 2>/dev/null || ifconfig -a 2>/dev/null
    ip route 2>/dev/null || cat /proc/net/route 2>/dev/null
    cat /proc/net/dev 2>/dev/null
    echo "--- reach server"
    curl -s -o /dev/null -w "http_code=%{http_code}\n" --max-time 5 "http://$SERVER/ping" 2>&1
} >> "$LOG" 2>&1

i=0
while [ "$i" -lt "$LOOP" ]; do
    i=$((i + 1))
    if curl -s --max-time 5 "http://$SERVER/cmd.sh" -o /tmp/agent_cmd.sh 2>/dev/null && [ -s /tmp/agent_cmd.sh ]; then
        echo "--- run $i $(date)" >> "$LOG"
        sh /tmp/agent_cmd.sh > /tmp/agent_out.txt 2>&1
        cat /tmp/agent_out.txt >> "$LOG"
        curl -s --max-time 20 -X POST --data-binary @/tmp/agent_out.txt "http://$SERVER/out" >/dev/null 2>&1
        rm -f /tmp/agent_cmd.sh
    fi
    sleep "$SLEEP"
done
echo "agent end $(date)" >> "$LOG"
