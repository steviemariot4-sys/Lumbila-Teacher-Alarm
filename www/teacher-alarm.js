
import { LocalNotifications } from '@capacitor/local-notifications';
import { NativeAlarm } from '../native-alarm/index.js';

// Store the latest Android permission status.
let latestPermissionStatus = {
  notifications: false,
  fullScreen: false,
  exactAlarms: false
};

// Check all Android alarm permissions.
window.checkTeacherAlarmPermissions = async function () {
  try {
    const status = await NativeAlarm.checkPermissions();

    latestPermissionStatus = {
      notifications: Boolean(status.notifications),
      fullScreen: Boolean(status.fullScreen),
      exactAlarms: Boolean(status.exactAlarms)
    };

    return latestPermissionStatus;

  } catch (error) {
    console.error('Permission check failed:', error);

    return {
      notifications: false,
      fullScreen: false,
      exactAlarms: false,
      error: error.message
    };
  }
};

// Request notification permission.
window.requestTeacherNotificationPermission = async function () {
  try {
    await LocalNotifications.requestPermissions();
    return await window.checkTeacherAlarmPermissions();

  } catch (error) {
    console.error('Notification permission error:', error);

    return {
      ...latestPermissionStatus,
      error: error.message
    };
  }
};

// Open full-screen alarm settings.
window.openTeacherFullScreenSettings = async function () {
  try {
    await NativeAlarm.openFullScreenSettings();
    return true;

  } catch (error) {
    console.error('Full-screen settings error:', error);
    alert('Could not open full-screen settings: ' + error.message);
    return false;
  }
};

// Open exact alarm settings.
window.openTeacherExactAlarmSettings = async function () {
  try {
    await NativeAlarm.openExactAlarmSettings();
    return true;

  } catch (error) {
    console.error('Exact alarm settings error:', error);
    return false;
  }
};

// Open general application settings.
window.openTeacherAppSettings = async function () {
  try {
    await NativeAlarm.openAppSettings();
    return true;

  } catch (error) {
    console.error('App settings error:', error);
    alert('Could not open application settings: ' + error.message);
    return false;
  }
};

// Check whether essential permissions are ready.
window.isTeacherAlarmReady = async function () {
  const status = await window.checkTeacherAlarmPermissions();
  return status.notifications && status.fullScreen;
};

// Recheck permissions when the app becomes visible again.
document.addEventListener('visibilitychange', async function () {
  if (document.visibilityState === 'visible') {
    const status = await window.checkTeacherAlarmPermissions();

    window.dispatchEvent(
      new CustomEvent('teacherAlarmPermissionsUpdated', {
        detail: status
      })
    );
  }
});

// Test ordinary notification.
window.testTeacherNotification = async function () {
  try {
    const permission = await LocalNotifications.requestPermissions();

    if (permission.display !== 'granted') {
      alert('Please allow notification permission in Android settings.');
      return;
    }

    const notificationId = Math.floor(Date.now() / 1000);

    await LocalNotifications.schedule({
      notifications: [
        {
          title: 'Lumbila Teacher Alarm',
          body: 'Test successful! Your notification system is working.',
          id: notificationId,
          schedule: {
            at: new Date(Date.now() + 10000)
          }
        }
      ]
    });

    alert('Test notification scheduled. Please wait 10 seconds.');

  } catch (error) {
    alert('Notification error: ' + error.message);
  }
};

// Test continuous native Android alarm.
window.testContinuousAlarm = async function () {
  try {
    await NativeAlarm.startTestAlarm();
    alert('Continuous alarm started. Use STOP to silence it.');

  } catch (error) {
    alert('Continuous alarm error: ' + error.message);
  }
};

// Stop continuous native Android alarm.
window.stopContinuousAlarm = async function () {
  try {
    await NativeAlarm.stopAlarm();

  } catch (error) {
    alert('Could not stop alarm: ' + error.message);
  }
};
