import React, { FC, useState, useEffect } from 'react';
import { format, getDaysInMonth, startOfMonth, getDay } from 'date-fns';
import { ChevronLeft, ChevronRight } from 'lucide-react';
import '../styles/CalendarView.css';
import { Chore } from '../types';

interface CalendarViewProps {
  chores: Chore[];
  currentMonth?: Date;
  onPrevMonth: () => void;
  onNextMonth: () => void;
}

const CalendarView: FC<CalendarViewProps> = ({
  chores,
  currentMonth = new Date(),
  onPrevMonth,
  onNextMonth,
}) => {
  const daysInMonth = getDaysInMonth(currentMonth);
  const firstDayOfMonth = getDay(startOfMonth(currentMonth));
  const monthName = format(currentMonth, 'MMMM yyyy');

  const getChoresForDay = (day: number): Chore[] => {
    const choreDate = new Date(currentMonth.getFullYear(), currentMonth.getMonth(), day);
    return chores.filter((chore) => {
      const choreDate = new Date(chore.dueDateTime);
      return (
        choreDate.getDate() === day &&
        choreDate.getMonth() === currentMonth.getMonth() &&
        choreDate.getFullYear() === currentMonth.getFullYear()
      );
    });
  };

  const days: (number | null)[] = [];
  for (let i = 0; i < firstDayOfMonth; i++) {
    days.push(null);
  }
  for (let i = 1; i <= daysInMonth; i++) {
    days.push(i);
  }

  return (
    <div className="calendar-view">
      <div className="calendar-header">
        <button onClick={onPrevMonth} className="nav-btn">
          <ChevronLeft size={20} />
        </button>
        <h2>{monthName}</h2>
        <button onClick={onNextMonth} className="nav-btn">
          <ChevronRight size={20} />
        </button>
      </div>

      <div className="calendar-grid">
        <div className="weekday-header">
          <div>Sun</div>
          <div>Mon</div>
          <div>Tue</div>
          <div>Wed</div>
          <div>Thu</div>
          <div>Fri</div>
          <div>Sat</div>
        </div>

        <div className="calendar-days">
          {days.map((day, index) => {
            const dayChores = day ? getChoresForDay(day) : [];
            return (
              <div key={index} className={`calendar-day ${!day ? 'empty' : ''}`}>
                {day && (
                  <>
                    <div className="day-number">{day}</div>
                    <div className="day-chores">
                      {dayChores.slice(0, 2).map((chore) => (
                        <div
                          key={chore.id}
                          className={`chore-item ${chore.status.toLowerCase()}`}
                          title={chore.title}
                        >
                          <span className="chore-title">{chore.title.substring(0, 15)}</span>
                        </div>
                      ))}
                      {dayChores.length > 2 && (
                        <div className="chore-more">+{dayChores.length - 2} more</div>
                      )}
                    </div>
                  </>
                )}
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export default CalendarView;
