
import { LocalNotifications } from '@capacitor/local-notifications';

window.testTeacherNotification = async function () {
  try {
    const permission = await LocalNotifications.requestPermissions();

    if (permission.display !== 'granted') {
      alert('Notification permission was not granted. Please allow notifications in Android settings.');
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
