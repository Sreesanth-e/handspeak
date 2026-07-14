from django.urls import path
from . import views

urlpatterns = [
    path('create/', views.create_meeting, name='create_meeting'),
    path('join/', views.join_meeting, name='join_meeting'),
    path('room/<str:meeting_id>/', views.meeting_room, name='meeting_room'),
    path('history/', views.meeting_history, name='meeting_history'),
]
