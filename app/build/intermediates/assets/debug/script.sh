#!/system/bin/sh
KEY="haptic_feedback_enabled"
STORE="system"

if ! command -v settings &> /dev/null; then
    exit 1
fi

if [ -f /system/bin/su ] && su -c "echo test" &> /dev/null; then
    current=$(su -c "settings get $STORE $KEY")
    use_root=1
else
    current=$(settings get $STORE $KEY)
    use_root=0
fi

current=$(echo "$current" | tr -d '[:space:]')

if [ "$current" = "1" ]; then
    new_val=0
elif [ "$current" = "0" ]; then
    new_val=1
else
    exit 1
fi

if [ "$use_root" = "1" ]; then
    su -c "settings put $STORE $KEY $new_val"
else
    settings put $STORE $KEY $new_val
fi
