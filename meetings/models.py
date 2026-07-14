from django.db import models
from django.contrib.auth.models import User

class Meeting(models.Model):
    meeting_id = models.CharField(max_length=50, unique=True)
    password = models.CharField(max_length=50)
    creator = models.ForeignKey(User, on_delete=models.CASCADE, related_name='created_meetings')
    participants = models.ManyToManyField(User, related_name='joined_meetings', blank=True)
    created_at = models.DateTimeField(auto_now_add=True)
    is_active = models.BooleanField(default=True)
    duration = models.IntegerField(default=0)  # in minutes

    def __str__(self):
        return f"Meeting {self.meeting_id} by {self.creator.username}"
