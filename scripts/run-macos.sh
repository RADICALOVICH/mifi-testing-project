#!/usr/bin/env bash
# Запуск уже настроенного Wiki_API_35 с установленной Wikipedia.
set -e
cd "$(dirname "$0")/.."
source scripts/env-macos.sh

avd=Wiki_API_35
device=emulator-5554
server=http://127.0.0.1:4723
appium_pid=""
emulator_pid=""
logs=$(mktemp -d "${TMPDIR:-/tmp}/wiki-tests.XXXXXX")
echo "Журналы эмулятора и Appium — $logs"

# Останавливаем только процессы, которые создал этот запуск.
cleanup() {
    if [ -n "$appium_pid" ]; then
        kill "$appium_pid" 2>/dev/null || true
        wait "$appium_pid" 2>/dev/null || true
    fi
    if [ -n "$emulator_pid" ] && kill -0 "$emulator_pid" 2>/dev/null; then
        if [ "$(adb -s "$device" emu avd name 2>/dev/null | head -1 | tr -d '\r')" = "$avd" ]; then
            adb -s "$device" emu kill >/dev/null || true
        else
            kill "$emulator_pid" 2>/dev/null || true
        fi
        wait "$emulator_pid" 2>/dev/null || true
    fi
}
trap cleanup EXIT

if ! adb devices | grep -q "^$device[[:space:]]"; then
    emulator -list-avds | grep -Fxq "$avd" || { echo "Создайте $avd по README"; exit 1; }
    echo "Запускаю $avd"
    emulator -avd "$avd" -port 5554 -no-window -no-snapshot -no-audio -gpu auto -memory 3072 \
        > "$logs/emulator.log" 2>&1 &
    emulator_pid=$!
fi

for i in {1..120}; do
    if [ "$(adb -s "$device" shell getprop sys.boot_completed 2>/dev/null)" = 1 ]; then
        break
    fi
    sleep 1
done
if [ "$(adb -s "$device" shell getprop sys.boot_completed 2>/dev/null)" != 1 ]; then
    echo "Эмулятор не загрузился за 120 секунд. Проверьте журнал запуска."
    exit 1
fi
if [ "$(adb -s "$device" emu avd name | head -1 | tr -d '\r')" != "$avd" ]; then
    echo "Ожидался $avd на порту 5554. Проверьте запущенные эмуляторы."
    exit 1
fi
if ! adb -s "$device" shell pm path org.wikipedia | grep -q '^package:'; then
    echo "Установите Wikipedia по инструкции в README."
    exit 1
fi

if ! curl -fsS --max-time 2 "$server/status" >/dev/null 2>&1; then
    echo "Запускаю Appium"
    appium --address 127.0.0.1 --port 4723 > "$logs/appium.log" 2>&1 &
    appium_pid=$!
    for i in {1..30}; do
        if curl -fsS --max-time 2 "$server/status" >/dev/null 2>&1; then
            break
        fi
        sleep 1
    done
fi
curl -fsS --max-time 3 "$server/status" >/dev/null || { echo "Appium недоступен"; exit 1; }

mvn clean test
