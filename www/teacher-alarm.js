
import { LocalNotifications } from '@capacitor/local-notifications';
import { NativeAlarm } from '../native-alarm/index.js';

// Test ordinary notification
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

// Test continuous native Android alarm
window.testContinuousAlarm = async function () {
  try {
    await NativeAlarm.startTestAlarm();
    alert('Continuous alarm started. Use STOP to silence it.');
  } catch (error) {
    alert('Continuous alarm error: ' + error.message);
  }
};

// Stop continuous native Android alarm
window.stopContinuousAlarm = async function () {
  try {
    await NativeAlarm.stopAlarm();
  } catch (error) {
    alert('Could not stop alarm: ' + error.message);
  }
};
