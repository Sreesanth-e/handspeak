from django.shortcuts import render, redirect, get_object_or_404
from django.contrib.auth.decorators import login_required
from .models import Meeting
import uuid
import random
import string

def generate_password(length=8):
    return ''.join(random.choices(string.ascii_uppercase + string.digits, k=length))

@login_required
def create_meeting(request):
    if request.method == 'POST':
        meeting_id = str(uuid.uuid4())[:8].upper()
        password = generate_password()
        meeting = Meeting.objects.create(
            meeting_id=meeting_id,
            password=password,
            creator=request.user
        )
        return render(request, 'meetings/create.html', {'meeting': meeting})
    
    # Pre-generate for display if needed, or just wait for POST
    # The SRS says "Generate a random unique Meeting ID and set the password"
    # I'll do it on POST to be safe.
    return render(request, 'meetings/create_init.html')

@login_required
def join_meeting(request):
    if request.method == 'POST':
        mid = request.POST.get('meeting_id')
        pwd = request.POST.get('password')
        try:
            meeting = Meeting.objects.get(meeting_id=mid, password=pwd)
            meeting.participants.add(request.user)
            return redirect('meeting_room', meeting_id=mid)
        except Meeting.DoesNotExist:
            return render(request, 'meetings/join.html', {'error': 'Invalid Meeting ID or Password'})
            
    return render(request, 'meetings/join.html')

@login_required
def meeting_room(request, meeting_id):
    meeting = get_object_or_404(Meeting, meeting_id=meeting_id)
    if request.user not in meeting.participants.all():
        meeting.participants.add(request.user)
    return render(request, 'meetings/room.html', {'meeting': meeting})

@login_required
def meeting_history(request):
    created_meetings = request.user.created_meetings.all().order_by('-created_at')
    joined_meetings = request.user.joined_meetings.all().order_by('-created_at')
    return render(request, 'meetings/history.html', {
        'created_meetings': created_meetings,
        'joined_meetings': joined_meetings
    })
